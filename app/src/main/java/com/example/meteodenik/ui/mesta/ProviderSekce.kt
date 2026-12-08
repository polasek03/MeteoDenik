package com.example.meteodenik.ui.mesta

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.meteodenik.R
import com.example.meteodenik.data.provider.MestoZProvideru
import com.example.meteodenik.ui.theme.MeteoDenikTheme

/**
 * Stavová obálka sekce pro testování čtení MestaProvideru přes ContentResolver.
 */
@Composable
fun ProviderSekce(
    modifier: Modifier = Modifier,
    viewModel: ProviderViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    ProviderSekceObsah(
        stav = stav,
        onVsechnaMesta = viewModel::nactiVsechnaMesta,
        onMesto2 = { viewModel.nactiMesto(2L) },
        onNeznamaCesta = viewModel::otestujNeznamouCestu,
        modifier = modifier
    )
}

/**
 * Bezstavové UI se třemi tlačítky pro dotaz na MestaProvider a výpisem výsledku.
 */
@Composable
fun ProviderSekceObsah(
    stav: ProviderUiState,
    onVsechnaMesta: () -> Unit,
    onMesto2: () -> Unit,
    onNeznamaCesta: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.provider_titulek),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OutlinedButton(onClick = onVsechnaMesta) {
                    Text(text = stringResource(R.string.provider_vsechna_mesta))
                }
                OutlinedButton(onClick = onMesto2) {
                    Text(text = stringResource(R.string.provider_mesto_2))
                }
                OutlinedButton(onClick = onNeznamaCesta) {
                    Text(text = stringResource(R.string.provider_neznama_cesta))
                }
            }
            when (stav) {
                ProviderUiState.Prazdny -> Unit
                is ProviderUiState.Polozky -> {
                    Spacer(modifier = Modifier.height(6.dp))
                    val text = if (stav.mesta.isEmpty()) {
                        stringResource(R.string.provider_prazdny_vysledek)
                    } else {
                        stav.mesta.map { m ->
                            if (m.teplota != null) {
                                stringResource(R.string.provider_radek_mesta, m.id, m.nazev, m.teplota)
                            } else {
                                stringResource(R.string.provider_radek_bez_mereni, m.id, m.nazev)
                            }
                        }.joinToString(separator = "\n")
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                is ProviderUiState.Chyba -> {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stav.zprava,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Preview(name = "Provider — položky (světlý)", showBackground = true)
@Preview(name = "Provider — položky (tmavý)", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProviderSekcePolozkyPreview() {
    MeteoDenikTheme {
        ProviderSekceObsah(
            stav = ProviderUiState.Polozky(
                listOf(
                    MestoZProvideru(id = 1L, nazev = "Zlín", teplota = 18.4),
                    MestoZProvideru(id = 2L, nazev = "Brno", teplota = null)
                )
            ),
            onVsechnaMesta = {},
            onMesto2 = {},
            onNeznamaCesta = {}
        )
    }
}

@Preview(name = "Provider — chyba", showBackground = true)
@Composable
private fun ProviderSekceChybaPreview() {
    MeteoDenikTheme {
        ProviderSekceObsah(
            stav = ProviderUiState.Chyba("Neznámé URI: content://com.example.meteodenik.provider/pocasi (kód -1)"),
            onVsechnaMesta = {},
            onMesto2 = {},
            onNeznamaCesta = {}
        )
    }
}
