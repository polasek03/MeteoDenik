package com.example.meteodenik.ui.mesta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meteodenik.R
import com.example.meteodenik.data.DuvodSelhani
import com.example.meteodenik.data.MeteoRepository
import com.example.meteodenik.data.VysledekSite
import com.example.meteodenik.model.Mesto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Stavový držák obrazovky seznamu měst v režimu offline-first: data čte výhradně
 * z databáze Room přes Flow a stav akcí skládá pomocí combine + stateIn.
 */
@HiltViewModel
class MestaViewModel @Inject constructor(
    private val repository: MeteoRepository
) : ViewModel() {

    private data class StavAkce(
        val nacitaSe: Boolean = false,
        val chyba: DuvodSelhani? = null,
        val chybaPridani: Int? = null
    )

    private val stavAkce = MutableStateFlow(StavAkce())

    val uiState: StateFlow<MestaUiState> = combine(
        repository.sledujMesta(),
        stavAkce
    ) { mesta, akce ->
        MestaUiState(
            mesta = mesta,
            nacitaSe = akce.nacitaSe,
            chyba = akce.chyba,
            chybaPridani = akce.chybaPridani
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MestaUiState(nacitaSe = true)
    )

    init {
        obnov()
    }

    fun pridejMesto(nazev: String) {
        val ocisteny = nazev.trim()
        if (ocisteny.isEmpty()) return

        viewModelScope.launch {
            stavAkce.update { it.copy(nacitaSe = true, chyba = null, chybaPridani = null) }
            try {
                when (val vysledek = repository.najdiMesta(ocisteny)) {
                    is VysledekSite.Uspech -> {
                        val nalezene = vysledek.data.firstOrNull()
                        if (nalezene == null) {
                            stavAkce.update { it.copy(chybaPridani = R.string.mesto_nenalezeno) }
                        } else {
                            val pridano = repository.pridejMesto(nalezene)
                            if (!pridano) {
                                stavAkce.update { it.copy(chybaPridani = R.string.mesto_duplikat) }
                            } else {
                                val chybaObnovy = repository.obnovPocasi(vynutit = true)
                                stavAkce.update { it.copy(chyba = chybaObnovy) }
                            }
                        }
                    }
                    is VysledekSite.Selhani -> {
                        stavAkce.update { it.copy(chyba = vysledek.duvod) }
                    }
                }
            } finally {
                stavAkce.update { it.copy(nacitaSe = false) }
            }
        }
    }

    fun zrusChybuPridani() {
        stavAkce.update { it.copy(chybaPridani = null) }
    }

    fun smazMesto(mesto: Mesto) {
        viewModelScope.launch {
            repository.smazMesto(mesto)
        }
    }

    fun obnov(vynutit: Boolean = false) {
        viewModelScope.launch {
            stavAkce.update { it.copy(nacitaSe = true, chyba = null) }
            try {
                val chyba = repository.obnovPocasi(vynutit)
                stavAkce.update { it.copy(chyba = chyba) }
            } finally {
                stavAkce.update { it.copy(nacitaSe = false) }
            }
        }
    }
}
