package com.example.meteodenik.ui.mesta

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkManager
import com.example.meteodenik.R
import com.example.meteodenik.data.CsvExport
import com.example.meteodenik.prace.Planovac
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Stavová obálka obrazovky seznamu měst: jediná funkce, která zná MestaViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MestaViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val rozsah = rememberCoroutineScope()
    val predmetExportu = stringResource(R.string.export_csv_predmet)
    val titulekVyberu = stringResource(R.string.export_csv_vyber_titulek)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.mesta_titulek)) },
                actions = {
                    IconButton(
                        onClick = {
                            rozsah.launch {
                                val uri = withContext(Dispatchers.IO) {
                                    CsvExport.vytvorCsv(context, stav.mesta)
                                }
                                val sdileni = CsvExport.sdilejIntent(uri, predmetExportu)
                                context.startActivity(Intent.createChooser(sdileni, titulekVyberu))
                            }
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_share),
                            contentDescription = stringResource(R.string.akce_sdilet_csv_popis),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    TextButton(onClick = { viewModel.obnov(vynutit = true) }) {
                        Text(
                            text = stringResource(R.string.akce_obnovit),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { insety ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insety)
        ) {
            HistorieSekce()
            PraceNaPozadiSekce()
            ProviderSekce()
            SeznamMestObsah(
                stav = stav,
                onPridatMesto = viewModel::pridejMesto,
                onZrusChybuPridani = viewModel::zrusChybuPridani,
                onSmazatMesto = viewModel::smazMesto,
                onZkusitZnovu = { viewModel.obnov(vynutit = true) },
                onMestoKliknuto = onMestoKliknuto,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PraceNaPozadiSekce(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val stavyHistorie by remember(context) {
        WorkManager.getInstance(context)
            .getWorkInfosForUniqueWorkFlow(Planovac.JMENO_HISTORIE_AKTUALIZACE)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val stavText = stavyHistorie.firstOrNull()?.state?.name
        ?: stringResource(R.string.prace_stav_nenaplanovano)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilledTonalButton(onClick = { Planovac.naplanujAktualizaciHistorie(context) }) {
                    Text(text = stringResource(R.string.prace_naplanovat_historii))
                }
                FilledTonalButton(onClick = { Planovac.naplanujDenniAktualizaci(context) }) {
                    Text(text = stringResource(R.string.prace_naplanovat_aktualizaci))
                }
                FilledTonalButton(onClick = { Planovac.aktualizujHned(context) }) {
                    Text(text = stringResource(R.string.prace_aktualizovat_hned))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.prace_stav_ulohy, stavText),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
