package com.noorlearn.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.domain.model.Ayah
import com.noorlearn.domain.repository.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    private val quranRepository: QuranRepository,
    private val userPreferences: UserPreferencesDataStore
) : ViewModel() {

    private val _bookmarkedAyahs = MutableStateFlow<List<Ayah>>(emptyList())
    val bookmarkedAyahs: StateFlow<List<Ayah>> = _bookmarkedAyahs.asStateFlow()

    private val _surahTitles = MutableStateFlow<Map<Int, String>>(emptyMap())
    val surahTitles: StateFlow<Map<Int, String>> = _surahTitles.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var currentUserId: String? = null

    init {
        loadBookmarkedAyahs()
    }

    fun loadBookmarkedAyahs() {
        viewModelScope.launch {
            _isLoading.value = true
            val userId = userPreferences.userId.first()
            currentUserId = userId

            var ids = userPreferences.bookmarkedAyahIds.first()
            if (!userId.isNullOrBlank() && !userId.startsWith("demo")) {
                val remoteIds = runCatching { quranRepository.getBookmarkedAyahIds(userId) }
                    .getOrDefault(emptySet())
                if (remoteIds.isNotEmpty()) {
                    userPreferences.mergeRemoteBookmarks(remoteIds)
                    ids = ids + remoteIds
                }
            }

            if (ids.isEmpty()) {
                _bookmarkedAyahs.value = emptyList()
                _isLoading.value = false
                return@launch
            }

            val surahs = quranRepository.getSurahs()
            _surahTitles.value = surahs.associate { surah ->
                surah.id to surah.nameRoman.ifBlank { surah.name }
            }

            val allAyahs = mutableListOf<Ayah>()
            var runningTotal = 0
            for (surah in surahs) {
                val surahStart = runningTotal + 1
                val surahEnd = runningTotal + surah.totalAyah
                if (ids.any { it in surahStart..surahEnd }) {
                    val ayahs = quranRepository.getAyahs(surah.id)
                    allAyahs.addAll(ayahs.filter { it.id in ids })
                }
                runningTotal = surahEnd
            }

            _bookmarkedAyahs.value = allAyahs.sortedBy { it.id }
            _isLoading.value = false
        }
    }

    fun removeBookmark(ayahId: Int) {
        viewModelScope.launch {
            userPreferences.toggleLocalBookmark(ayahId)
            _bookmarkedAyahs.value = _bookmarkedAyahs.value.filter { it.id != ayahId }
            val userId = currentUserId
            if (!userId.isNullOrBlank() && !userId.startsWith("demo")) {
                runCatching { quranRepository.toggleBookmark(userId, ayahId) }
            }
        }
    }
}
