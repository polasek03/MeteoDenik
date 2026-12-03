package com.example.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.meteodenik.data.MeteoRepository
import com.example.meteodenik.model.MeteoZaznam
import com.example.meteodenik.model.Mesto
import com.example.meteodenik.navigace.Detail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * Neměnný stav obrazovky detailu města.
 */
data class DetailUiState(
    val mesto: Mesto? = null,
    val pocasi: MeteoZaznam? = null,
    val nacitaSe: Boolean = false
)

/**
 * Stavový držák obrazovky detailu v režimu offline-first; čte město i poslední
 * měření z databáze Room přes Flow podle navigačního argumentu.
 */
@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: MeteoRepository
) : ViewModel() {

    private val argumenty: Detail = savedStateHandle.toRoute()

    val uiState: StateFlow<DetailUiState> = repository.sledujMesta()
        .map { seznam ->
            val radek = seznam.firstOrNull { it.mesto.id == argumenty.mestoId }
            DetailUiState(mesto = radek?.mesto, pocasi = radek?.pocasi)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState()
        )
}
