package com.example.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.meteodenik.data.MeteoRepository
import com.example.meteodenik.data.VysledekSite
import com.example.meteodenik.model.MeteoZaznam
import com.example.meteodenik.model.Mesto
import com.example.meteodenik.navigace.Detail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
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
 * Stavový držák obrazovky detailu napojený přes Hilt; čte navigační argument přes
 * SavedStateHandle.toRoute() a načítá město i aktuální počasí z Repository.
 */
@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: MeteoRepository
) : ViewModel() {

    private val argumenty: Detail = savedStateHandle.toRoute()

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val seznam = repository.sledujMesta().firstOrNull().orEmpty()
            val radek = seznam.firstOrNull { it.mesto.id == argumenty.mestoId }
            val mesto = radek?.mesto
            _uiState.value = DetailUiState(mesto = mesto, pocasi = radek?.pocasi)
            if (mesto != null && radek.pocasi == null) {
                _uiState.update { it.copy(nacitaSe = true) }
                try {
                    when (val vysledek = repository.aktualniPocasi(mesto)) {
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
