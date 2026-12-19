package com.yeditepe.go.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yeditepe.go.data.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OnboardingViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {
    private val _page = MutableStateFlow(0)
    val page: StateFlow<Int> = _page.asStateFlow()

    fun nextPage(): Boolean {
        if (_page.value == PAGE_COUNT - 1) return false
        _page.update { it + 1 }
        return true
    }

    fun previousPage(): Boolean {
        if (_page.value == 0) return false
        _page.update { it - 1 }
        return true
    }

    fun finish() {
        viewModelScope.launch { settingsRepository.setOnboardingDone() }
    }

    companion object {
        const val PAGE_COUNT = 3
    }
}
