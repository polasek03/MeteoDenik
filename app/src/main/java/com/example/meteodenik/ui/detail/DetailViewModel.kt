package com.example.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import com.example.meteodenik.data.MestaZdroj
import com.example.meteodenik.model.Mesto
import com.example.meteodenik.navigace.Detail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Neměnný stav obrazovky detailu města.
 */
data class DetailUiState(
    val mesto: Mesto? = null
)

/**
 * Stavový držák obrazovky detailu; čte navigační argument přes SavedStateHandle.toRoute().
 */
class DetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val argumenty: Detail = savedStateHandle.toRoute()

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        _uiState.value = DetailUiState(mesto = MestaZdroj.podleId(argumenty.mestoId))
    }
}
