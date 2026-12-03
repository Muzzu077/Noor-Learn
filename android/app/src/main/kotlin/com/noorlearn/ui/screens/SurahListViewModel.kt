package com.noorlearn.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.domain.model.QuranJuz
import com.noorlearn.domain.model.Surah
import com.noorlearn.domain.usecase.GetJuzListUseCase
import com.noorlearn.domain.usecase.GetSurahListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SurahListViewModel @Inject constructor(
    private val getSurahListUseCase: GetSurahListUseCase,
    private val getJuzListUseCase: GetJuzListUseCase
) : ViewModel() {

    private val _surahs = MutableStateFlow<List<Surah>>(emptyList())
    val surahs: StateFlow<List<Surah>> = _surahs.asStateFlow()

    private val _juzList = MutableStateFlow<List<QuranJuz>>(emptyList())
    val juzList: StateFlow<List<QuranJuz>> = _juzList.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadQuranIndex()
    }

    private fun loadQuranIndex() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _surahs.value = getSurahListUseCase()
                _juzList.value = getJuzListUseCase()
            } catch (_: Exception) {
                // Handled by empty states
            } finally {
                _isLoading.value = false
            }
        }
    }
}
