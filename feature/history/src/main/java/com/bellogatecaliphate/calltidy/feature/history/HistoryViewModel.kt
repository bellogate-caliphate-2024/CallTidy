package com.bellogatecaliphate.calltidy.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bellogatecaliphate.calltidy.core.model.DeletedCallRecord
import com.bellogatecaliphate.calltidy.domain.usecase.ClearHistoryUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.GetDeletedCallsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getDeletedCallsUseCase: GetDeletedCallsUseCase,
    private val clearHistoryUseCase: ClearHistoryUseCase
) : ViewModel() {

    private val _deletedCalls = MutableStateFlow<List<DeletedCallRecord>>(emptyList())
    val deletedCalls: StateFlow<List<DeletedCallRecord>> = _deletedCalls.asStateFlow()

    init {
        viewModelScope.launch {
            getDeletedCallsUseCase().collect {
                _deletedCalls.value = it
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            clearHistoryUseCase()
        }
    }
}
