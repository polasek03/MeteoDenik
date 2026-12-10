package com.example.meteodenik.ui.mesta

import android.content.ContentUris
import android.net.Uri
import android.util.Log
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meteodenik.data.provider.MestaKontrakt
import com.example.meteodenik.data.provider.MestaProviderKlient
import com.example.meteodenik.data.provider.MestoZProvideru
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Stav UI pro testovací sekci čtení vlastního ContentProvideru přes ContentResolver.
 */
sealed interface ProviderUiState {
    data object Prazdny : ProviderUiState
    data class Polozky(val mesta: List<MestoZProvideru>) : ProviderUiState
    data class Chyba(val zprava: String) : ProviderUiState
}

/**
 * ViewModel obsluhující dotazy na MestaProvider přes MestaProviderKlient (bez Contextu ve ViewModelu).
 */
@HiltViewModel
class ProviderViewModel @Inject constructor(
    private val klient: MestaProviderKlient
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProviderUiState>(ProviderUiState.Prazdny)
    val uiState: StateFlow<ProviderUiState> = _uiState.asStateFlow()

    fun nactiVsechnaMesta() {
        dotaz(MestaKontrakt.URI_MESTA, zalogujTypy = true)
    }

    fun nactiMesto(id: Long = 2L) {
        val uri = ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, id)
        dotaz(uri, zalogujTypy = false)
    }

    fun otestujNeznamouCestu() {
        val uri = "content://${MestaKontrakt.AUTHORITY}/pocasi".toUri()
        dotaz(uri, zalogujTypy = false)
    }

    private fun dotaz(uri: Uri, zalogujTypy: Boolean) {
        viewModelScope.launch {
            try {
                if (zalogujTypy) {
                    val typSeznam = klient.zjistiTyp(MestaKontrakt.URI_MESTA)
                    val typJeden = klient.zjistiTyp(
                        ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, 3L)
                    )
                    Log.d(TAG, "MIME seznam: $typSeznam, MIME jeden: $typJeden")
                } else {
                    Log.d(TAG, "MIME ($uri): ${klient.zjistiTyp(uri)}")
                }
                val polozky = klient.precti(uri)
                Log.d(TAG, "Výsledek ($uri): $polozky")
                _uiState.value = ProviderUiState.Polozky(polozky)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Chyba při čtení ($uri): ${e.message}")
                _uiState.value = ProviderUiState.Chyba(e.message.orEmpty())
            }
        }
    }

    private companion object {
        const val TAG = "Provider"
    }
}
