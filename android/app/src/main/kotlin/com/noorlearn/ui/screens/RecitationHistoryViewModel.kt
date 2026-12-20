package com.noorlearn.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.domain.model.RecitationLog
import com.noorlearn.domain.repository.QuranRepository
import com.noorlearn.domain.usecase.GetRecitationLogsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecitationHistoryViewModel @Inject constructor(
    private val getRecitationLogsUseCase: GetRecitationLogsUseCase,
    private val quranRepository: QuranRepository,
    private val userPreferences: UserPreferencesDataStore
) : ViewModel() {

    private val _recitationLogs = MutableStateFlow<List<RecitationLog>>(emptyList())
    val recitationLogs: StateFlow<List<RecitationLog>> = _recitationLogs.asStateFlow()

    private val _ayahLabels = MutableStateFlow<Map<Int, String>>(emptyMap())
    val ayahLabels: StateFlow<Map<Int, String>> = _ayahLabels.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var surahCumulativeRanges: List<Triple<IntRange, String, Int>> = emptyList()

    init {
        viewModelScope.launch {
            runCatching {
                val surahs = quranRepository.getSurahs().sortedBy { it.id }
                var cursor = 1
                surahCumulativeRanges = surahs.map { surah ->
                    val count = surah.totalAyah.coerceAtLeast(1)
                    val range = cursor until (cursor + count)
                    val startOffset = cursor
                    cursor += count
                    Triple(range, surah.nameRoman, startOffset)
                }
                rebuildAyahLabels(_recitationLogs.value)
            }
        }
        loadRecitationLogs()
    }

    private fun rebuildAyahLabels(logs: List<RecitationLog>) {
        if (surahCumulativeRanges.isEmpty() || logs.isEmpty()) return
        val map = mutableMapOf<Int, String>()
        logs.forEach { log ->
            val match = surahCumulativeRanges.firstOrNull { (range, _, _) -> log.ayahId in range }
            if (match != null) {
                val localNum = (log.ayahId - match.third + 1).coerceAtLeast(1)
                map[log.ayahId] = "${match.second} • Ayah $localNum"
            }
        }
        _ayahLabels.value = map
    }

    fun loadRecitationLogs() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            userPreferences.userId.collect { userId ->
                val queryUserId = userId ?: "guest"
                try {
                    val result = getRecitationLogsUseCase(queryUserId)
                    if (result.isSuccess) {
                        val sorted = result.getOrDefault(emptyList()).sortedByDescending { it.createdAt.toLongOrNull() ?: 0L }
                        _recitationLogs.value = sorted
                        rebuildAyahLabels(sorted)
                    } else {
                        _error.value = result.exceptionOrNull()?.message ?: "Failed to load history"
                    }
                } catch (e: Exception) {
                    _error.value = e.message ?: "Failed to load history"
                } finally {
                    _isLoading.value = false
                }
            }
        }
    }
}
