package com.example.meteodenik.ui.detail

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.meteodenik.R
import com.example.meteodenik.model.MeteoZaznam
import com.example.meteodenik.model.Mesto
import com.example.meteodenik.model.StavPocasi
import com.example.meteodenik.ui.mesta.popis
import com.example.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val CAS_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("d. M. yyyy HH:mm")

/**
 * Stavová obálka obrazovky detailu města; čte stav z DetailViewModelu.
 */
@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    DetailObsah(
        stav = stav,
        onZpet = onZpet,
        modifier = modifier
    )
}

/**
 * Bezstavový obsah obrazovky detailu města s názvem, teplotou, popisem stavu,
 * vlhkostí, rychlostí větru, časem měření a tlačítkem Zpět.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailObsah(
    stav: DetailUiState,
    onZpet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.title_activity_detail_mesta)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { insety ->
        Column(modifier = Modifier.padding(insety)) {
            if (stav.nacitaSe) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val mesto = stav.mesto
                if (mesto != null) {
                    Text(
                        text = mesto.nazev,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    val pocasi = stav.pocasi
                    if (pocasi != null) {
                        Text(
                            text = stringResource(
                                R.string.mesto_radek_pocasi,
                                pocasi.teplotaC,
                                stringResource(pocasi.stav.popis())
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(R.string.detail_vlhkost, pocasi.vlhkostProcent),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = stringResource(R.string.detail_vitr, pocasi.rychlostVetruKmH),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = stringResource(
                                R.string.detail_cas_mereni,
                                pocasi.cas.format(CAS_FORMAT)
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (!stav.nacitaSe) {
                        Text(
                            text = stringResource(R.string.teplota_chybi),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        text = stringResource(R.string.mesto_nezname),
                        style = MaterialTheme.typography.headlineMedium
                    )
                }

                Button(
                    onClick = onZpet,
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    Text(text = stringResource(R.string.zpet))
                }
            }
        }
    }
}

@Preview(name = "Detail — světlý", showBackground = true)
@Preview(name = "Detail — tmavý", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DetailObsahPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(
                mesto = Mesto(id = 1, nazev = "Zlín", sirka = 49.2265, delka = 17.6683),
                pocasi = MeteoZaznam(
                    cas = LocalDateTime.of(2026, 11, 29, 13, 15),
                    teplotaC = 24.3,
                    vlhkostProcent = 58,
                    rychlostVetruKmH = 12.4,
                    stav = StavPocasi.POLOJASNO
                )
            ),
            onZpet = {}
        )
    }
}

@Preview(name = "Detail — bez počasí", showBackground = true)
@Composable
private fun DetailObsahBezPocasiPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(
                mesto = Mesto(id = 2, nazev = "Brno", sirka = 49.1951, delka = 16.6068),
                pocasi = null
            ),
            onZpet = {}
        )
    }
}

@Preview(name = "Detail — neexistující město", showBackground = true)
@Composable
private fun DetailObsahNenalezenoPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(mesto = null),
            onZpet = {}
        )
    }
}
