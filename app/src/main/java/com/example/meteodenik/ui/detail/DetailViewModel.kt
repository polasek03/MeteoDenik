package com.example.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.meteodenik.data.MestaZdroj
import com.example.meteodenik.data.Repozitare
import com.example.meteodenik.data.VysledekSite
import com.example.meteodenik.model.MeteoZaznam
import com.example.meteodenik.model.Mesto
import com.example.meteodenik.navigace.Detail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Neměnný stav obrazovky detailu města.
 */
data class DetailUiState(
    val mesto: Mesto? = null,
    val pocasi: MeteoZaznam? = null,
    val nacitaSe: Boolean = false
)

/**
 * Stavový držák obrazovky detailu; čte navigační argument přes SavedStateHandle.toRoute()
 * a vyžádá si aktuální počasí z Repository (při otevření ze seznamu využije cache).
 */
class DetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val argumenty: Detail = savedStateHandle.toRoute()

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        val mesto = MestaZdroj.podleId(argumenty.mestoId)
        _uiState.value = DetailUiState(mesto = mesto)
        if (mesto != null) {
            viewModelScope.launch {
                _uiState.update { it.copy(nacitaSe = true) }
                try {
                    when (val vysledek = Repozitare.meteo.aktualniPocasi(mesto)) {
                        is VysledekSite.Uspech -> {
                            _uiState.update { it.copy(pocasi = vysledek.data) }
                        }
                        is VysledekSite.Selhani -> Unit
                    }
                } finally {
                    _uiState.update { it.copy(nacitaSe = false) }
                }
            }
        }
    }
}
