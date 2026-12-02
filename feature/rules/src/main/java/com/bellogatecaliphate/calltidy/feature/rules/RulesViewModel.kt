package com.bellogatecaliphate.calltidy.feature.rules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bellogatecaliphate.calltidy.core.model.MatchType
import com.bellogatecaliphate.calltidy.core.model.SpamRule
import com.bellogatecaliphate.calltidy.data.rules.repository.RulesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RulesViewModel @Inject constructor(
    private val rulesRepository: RulesRepository
) : ViewModel() {

    private val _rules = MutableStateFlow<List<SpamRule>>(emptyList())
    val rules: StateFlow<List<SpamRule>> = _rules.asStateFlow()

    init {
        viewModelScope.launch {
            rulesRepository.getRules().collect {
                _rules.value = it
            }
        }
    }

    fun addRule(number: String, matchType: MatchType, onComplete: () -> Unit) {
        if (number.isBlank()) return
        viewModelScope.launch {
            rulesRepository.addRule(SpamRule(number = number.trim(), matchType = matchType))
            onComplete()
        }
    }

    fun deleteRule(ruleId: Long) {
        viewModelScope.launch {
            rulesRepository.deleteRule(ruleId)
        }
    }

    fun deleteAllRules() {
        viewModelScope.launch {
            rulesRepository.deleteAllRules()
        }
    }
}
