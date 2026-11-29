package com.example.meteodenik.ui.mesta

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.meteodenik.R

/**
 * Stavová obálka obrazovky seznamu měst: jediná funkce, která zná MestaViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MestaViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.mesta_titulek)) },
                actions = {
                    // Uživatelské gesto = vynucená obnova, cache Repository se obejde.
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
        SeznamMestObsah(
            stav = stav,
            onZkusitZnovu = { viewModel.obnov(vynutit = true) },
            onMestoKliknuto = { id ->
                viewModel.vyberMesto(id)
                onMestoKliknuto(id)
            },
            modifier = Modifier.padding(insety)
        )
    }
}
