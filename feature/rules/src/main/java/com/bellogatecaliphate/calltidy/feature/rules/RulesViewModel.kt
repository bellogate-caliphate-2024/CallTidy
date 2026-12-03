package com.bellogatecaliphate.calltidy.feature.rules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bellogatecaliphate.calltidy.core.model.MatchType
import com.bellogatecaliphate.calltidy.core.model.SpamRule
import com.bellogatecaliphate.calltidy.domain.usecase.AddRuleUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.DeleteAllRulesUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.DeleteRuleUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.GetRulesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RulesViewModel @Inject constructor(
    private val getRulesUseCase: GetRulesUseCase,
    private val addRuleUseCase: AddRuleUseCase,
    private val deleteRuleUseCase: DeleteRuleUseCase,
    private val deleteAllRulesUseCase: DeleteAllRulesUseCase
) : ViewModel() {

    private val _rules = MutableStateFlow<List<SpamRule>>(emptyList())
    val rules: StateFlow<List<SpamRule>> = _rules.asStateFlow()

    init {
        viewModelScope.launch {
            getRulesUseCase().collect {
                _rules.value = it
            }
        }
    }

    fun addRule(number: String, matchType: MatchType, onComplete: () -> Unit) {
        if (number.isBlank()) return
        viewModelScope.launch {
            addRuleUseCase(SpamRule(number = number, matchType = matchType))
            onComplete()
        }
    }

    fun deleteRule(ruleId: Long) {
        viewModelScope.launch {
            deleteRuleUseCase(ruleId)
        }
    }

    fun deleteAllRules() {
        viewModelScope.launch {
            deleteAllRulesUseCase()
        }
    }
}
