package com.example.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meteodenik.data.HistorieZdroj
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel pro načítání týdenní historie teplot bez blokování hlavního vlákna.
 */
@HiltViewModel
class HistorieViewModel @Inject constructor(
    private val zdroj: HistorieZdroj
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistorieUiState())
    val uiState: StateFlow<HistorieUiState> = _uiState.asStateFlow()

    fun nactiHistorii(nazevMesta: String = "Zlín") {
        if (_uiState.value.nacitaSe) return
        viewModelScope.launch {
            _uiState.update { it.copy(nacitaSe = true, chyba = null) }
            Log.d(TAG, "HistorieViewModel před voláním: ${Thread.currentThread().name}")
            try {
                val hodnoty = zdroj.tydenniHistorie(nazevMesta)
                Log.d(TAG, "HistorieViewModel po volání: ${Thread.currentThread().name}")
                _uiState.update {
                    it.copy(
                        nacitaSe = false,
                        hodnoty = hodnoty,
                        chyba = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.d(TAG, "HistorieViewModel chyba: ${Thread.currentThread().name}")
                _uiState.update {
                    it.copy(
                        nacitaSe = false,
                        chyba = e.message.orEmpty()
                    )
                }
            }
        }
    }

    private companion object {
        const val TAG = "Vlakna"
    }
}
