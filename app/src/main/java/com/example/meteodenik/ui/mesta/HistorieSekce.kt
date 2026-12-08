package com.example.meteodenik.ui.mesta

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.meteodenik.R
import com.example.meteodenik.ui.theme.MeteoDenikTheme

/**
 * Stavová obálka sekce týdenní historie nad seznamem měst.
 */
@Composable
fun HistorieSekce(
    modifier: Modifier = Modifier,
    viewModel: HistorieViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    HistorieSekceObsah(
        stav = stav,
        onNacist = { viewModel.nactiHistorii() },
        modifier = modifier
    )
}

/**
 * Bezstavové UI pro zobrazení tlačítka a výsledku načítání týdenní historie.
 */
@Composable
fun HistorieSekceObsah(
    stav: HistorieUiState,
    onNacist: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.historie_titulek),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Button(
                    onClick = onNacist,
                    enabled = !stav.nacitaSe
                ) {
                    Text(text = stringResource(R.string.historie_nacist))
                }
            }
            when {
                stav.nacitaSe -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.historie_nacita_se),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                stav.chyba != null -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (stav.chyba.isBlank()) {
                            stringResource(R.string.historie_chyba_neznama)
                        } else {
                            stringResource(R.string.historie_chyba, stav.chyba)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                stav.hodnoty.isNotEmpty() -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    val textHodnot = stav.hodnoty
                        .map { teplota -> stringResource(R.string.teplota_format, teplota) }
                        .joinToString(separator = " · ")
                    Text(
                        text = textHodnot,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(name = "Historie — načteno (světlý)", showBackground = true)
@Preview(name = "Historie — načteno (tmavý)", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HistorieSekceNactenoPreview() {
    MeteoDenikTheme {
        HistorieSekceObsah(
            stav = HistorieUiState(hodnoty = listOf(12.4, 14.1, 10.8, 8.5, 9.2, 13.0, 15.6)),
            onNacist = {}
        )
    }
}

@Preview(name = "Historie — načítá se", showBackground = true)
@Composable
private fun HistorieSekceNacitaSePreview() {
    MeteoDenikTheme {
        HistorieSekceObsah(
            stav = HistorieUiState(nacitaSe = true),
            onNacist = {}
        )
    }
}

@Preview(name = "Historie — chyba", showBackground = true)
@Composable
private fun HistorieSekceChybaPreview() {
    MeteoDenikTheme {
        HistorieSekceObsah(
            stav = HistorieUiState(chyba = "Historie není k dispozici"),
            onNacist = {}
        )
    }
}
