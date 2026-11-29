package com.example.meteodenik.ui.mesta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meteodenik.R
import com.example.meteodenik.data.DuvodSelhani
import com.example.meteodenik.data.MeteoRepository
import com.example.meteodenik.data.VysledekSite
import com.example.meteodenik.model.MeteoZaznam
import com.example.meteodenik.model.Mesto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Stavový držák obrazovky seznamu měst napojený přes Hilt na Room (Flow) a MeteoRepository.
 */
@HiltViewModel
class MestaViewModel @Inject constructor(
    private val repository: MeteoRepository
) : ViewModel() {

    private val pocasiPodleId = mutableMapOf<Int, MeteoZaznam>()

    private val _uiState = MutableStateFlow(MestaUiState())
    val uiState: StateFlow<MestaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.sledujMesta().collect { seznamZDatabaze ->
                val spojene = seznamZDatabaze.map { radek ->
                    val ulozene = pocasiPodleId[radek.mesto.id] ?: radek.pocasi
                    radek.copy(pocasi = ulozene)
                }
                _uiState.update { it.copy(mesta = spojene) }
            }
        }
        obnov()
    }

    fun pridejMesto(nazev: String) {
        val ocisteny = nazev.trim()
        if (ocisteny.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(nacitaSe = true, chyba = null, chybaPridani = null) }
            try {
                when (val vysledek = repository.najdiMesta(ocisteny)) {
                    is VysledekSite.Uspech -> {
                        val nalezene = vysledek.data.firstOrNull()
                        if (nalezene == null) {
                            _uiState.update { it.copy(chybaPridani = R.string.mesto_nenalezeno) }
                        } else {
                            val pridano = repository.pridejMesto(nalezene)
                            if (!pridano) {
                                _uiState.update { it.copy(chybaPridani = R.string.mesto_duplikat) }
                            }
                        }
                    }
                    is VysledekSite.Selhani -> {
                        _uiState.update { it.copy(chyba = vysledek.duvod) }
                    }
                }
            } finally {
                _uiState.update { it.copy(nacitaSe = false) }
            }
        }
    }

    fun zrusChybuPridani() {
        _uiState.update { it.copy(chybaPridani = null) }
    }

    fun smazMesto(mesto: Mesto) {
        viewModelScope.launch {
            pocasiPodleId.remove(mesto.id)
            repository.smazMesto(mesto)
        }
    }

    fun obnov(vynutit: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(nacitaSe = true, chyba = null) }
            try {
                var prvniChyba: DuvodSelhani? = null
                val aktualniMesta = _uiState.value.mesta
                for (radek in aktualniMesta) {
                    when (val vysledek = repository.aktualniPocasi(radek.mesto, vynutit)) {
                        is VysledekSite.Uspech -> {
                            pocasiPodleId[radek.mesto.id] = vysledek.data
                        }
                        is VysledekSite.Selhani -> {
                            if (prvniChyba == null) prvniChyba = vysledek.duvod
                        }
                    }
                }
                _uiState.update { stav ->
                    stav.copy(
                        mesta = stav.mesta.map { radek ->
                            radek.copy(pocasi = pocasiPodleId[radek.mesto.id] ?: radek.pocasi)
                        },
                        chyba = prvniChyba
                    )
                }
            } finally {
                _uiState.update { it.copy(nacitaSe = false) }
            }
        }
    }
}
