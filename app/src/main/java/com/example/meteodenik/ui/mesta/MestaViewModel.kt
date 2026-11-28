package com.example.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meteodenik.data.MestaZdroj
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

/**
 * Stavový držák obrazovky seznamu měst; drží vybrané město v SavedStateHandle
 * a spojuje seznam ze sdíleného zdroje dat do jediného StateFlow<MestaUiState>.
 */
class MestaViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val vybraneMestoId: StateFlow<Int?> =
        savedStateHandle.getStateFlow<Int?>(KLIC_VYBRANE_MESTO, null)

    private val _jeDuplikat = MutableStateFlow(false)

    val uiState: StateFlow<MestaUiState> =
        combine(
            MestaZdroj.mesta,
            vybraneMestoId,
            _jeDuplikat
        ) { seznam, vybraneId, jeDuplikat ->
            MestaUiState(
                mesta = seznam,
                vybraneMestoId = vybraneId,
                jeDuplikat = jeDuplikat
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MestaUiState()
        )

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id
    }

    fun pridejMesto(nazev: String): Boolean {
        val ocisteny = nazev.trim()
        if (ocisteny.isEmpty()) return false

        val uzExistuje = MestaZdroj.mesta.value.any {
            it.nazev.trim().equals(ocisteny, ignoreCase = true)
        }
        if (uzExistuje) {
            _jeDuplikat.value = true
            return false
        }

        MestaZdroj.pridej(ocisteny)
        _jeDuplikat.value = false
        return true
    }

    fun zrusChybuDuplikatu() {
        _jeDuplikat.value = false
    }

    fun smazMesto(id: Int) {
        MestaZdroj.smaz(id)
        if (savedStateHandle.get<Int>(KLIC_VYBRANE_MESTO) == id) {
            savedStateHandle[KLIC_VYBRANE_MESTO] = null
        }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("Stav", "MestaViewModel onCleared")
    }
}
