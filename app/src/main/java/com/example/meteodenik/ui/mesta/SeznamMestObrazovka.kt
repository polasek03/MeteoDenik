package com.example.meteodenik.ui.mesta

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.meteodenik.R
import com.example.meteodenik.model.Mesto
import com.example.meteodenik.ui.theme.MeteoDenikTheme

internal val ukazkovaMesta = listOf(
    Mesto(id = 1, nazev = "Zlín", teplotaC = 21.4),
    Mesto(id = 2, nazev = "Brno", teplotaC = 23.1),
    Mesto(id = 3, nazev = "Uherské Hradiště", teplotaC = null)
)

/**
 * Bezstavová karta jednoho města s kruhovou značkou, teplotou, zvýrazněním výběru a tlačítkem pro smazání.
 */
@Composable
fun MestoKarta(
    mesto: Mesto,
    onSmazat: () -> Unit,
    modifier: Modifier = Modifier,
    vybrane: Boolean = false
) {
    val smazatPopis = stringResource(R.string.mesto_smazat_popis, mesto.nazev)

    Card(
        modifier = modifier.fillMaxWidth(),
        border = if (vybrane) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .semantics { contentDescription = mesto.nazev },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mesto.nazev.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mesto.nazev,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (mesto.teplotaC != null) {
                        stringResource(R.string.mesto_teplota, mesto.teplotaC)
                    } else {
                        stringResource(R.string.mesto_teplota_neznama)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TextButton(
                onClick = onSmazat,
                modifier = Modifier.semantics { contentDescription = smazatPopis }
            ) {
                Text(text = stringResource(R.string.mesto_smazat))
            }
        }
    }
}

/**
 * Bezstavový vstupní řádek pro přidání města se zobrazením validační chyby duplicity.
 */
@Composable
fun PridatMestoRadek(
    nazev: String,
    onNazevChange: (String) -> Unit,
    onPridat: () -> Unit,
    jeChyba: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = nazev,
            onValueChange = onNazevChange,
            label = { Text(stringResource(R.string.mesto_pole_label)) },
            singleLine = true,
            isError = jeChyba,
            supportingText = if (jeChyba) {
                { Text(stringResource(R.string.mesto_duplikat)) }
            } else {
                null
            },
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Button(
            onClick = onPridat,
            enabled = nazev.isNotBlank()
        ) {
            Text(text = stringResource(R.string.mesto_pridat))
        }
    }
}

/**
 * Bezstavový seznam měst s ošetřeným prázdným stavem a reakcí na výběr či smazání města.
 */
@Composable
fun MestaSeznam(
    mesta: List<Mesto>,
    vybraneMestoId: Int?,
    onMestoKliknuto: (Int) -> Unit,
    onSmazatMesto: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (mesta.isEmpty()) {
        Text(
            text = stringResource(R.string.mesta_prazdno),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(vertical = 32.dp)
        )
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = mesta,
                key = { mesto -> mesto.id }
            ) { mesto ->
                MestoKarta(
                    mesto = mesto,
                    vybrane = mesto.id == vybraneMestoId,
                    onSmazat = { onSmazatMesto(mesto.id) },
                    modifier = Modifier.clickable { onMestoKliknuto(mesto.id) }
                )
            }
        }
    }
}

/**
 * Stavová obálka obrazovky seznamu měst: jediná funkce, která zná ViewModel.
 */
@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MestaViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()

    SeznamMestObsah(
        stav = stav,
        onMestoKliknuto = { id ->
            viewModel.vyberMesto(id)
            onMestoKliknuto(id)
        },
        onPridejMesto = viewModel::pridejMesto,
        onZrusChybu = viewModel::zrusChybuDuplikatu,
        onSmazatMesto = viewModel::smazMesto,
        modifier = modifier
    )
}

/**
 * Bezstavový obsah obrazovky seznamu měst ve Scaffoldu; dostane hotový UiState a lambdy.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeznamMestObsah(
    stav: MestaUiState,
    onMestoKliknuto: (Int) -> Unit,
    onPridejMesto: (String) -> Boolean,
    onZrusChybu: () -> Unit,
    onSmazatMesto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    vychoziRozepsanyNazev: String = ""
) {
    // Rozepsaný text patří jednomu vstupnímu poli a nepracuje s ním žádná business logika, proto patří do rememberSaveable v UI, ne do ViewModelu.
    var rozepsanyNazev by rememberSaveable { mutableStateOf(vychoziRozepsanyNazev) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.mesta_titulek)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            PridatMestoRadek(
                nazev = rozepsanyNazev,
                onNazevChange = {
                    rozepsanyNazev = it
                    onZrusChybu()
                },
                onPridat = {
                    if (onPridejMesto(rozepsanyNazev)) {
                        rozepsanyNazev = ""
                    }
                },
                jeChyba = stav.jeDuplikat
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = pluralStringResource(R.plurals.mesta_pocet, stav.mesta.size, stav.mesta.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            MestaSeznam(
                mesta = stav.mesta,
                vybraneMestoId = stav.vybraneMestoId,
                onMestoKliknuto = onMestoKliknuto,
                onSmazatMesto = onSmazatMesto
            )
        }
    }
}

@Preview(name = "Obrazovka — světlá", showBackground = true)
@Preview(name = "Obrazovka — tmavá", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SeznamMestObsahPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkovaMesta, vybraneMestoId = 2),
            onMestoKliknuto = {},
            onPridejMesto = { true },
            onZrusChybu = {},
            onSmazatMesto = {},
            vychoziRozepsanyNazev = "Otrokovice"
        )
    }
}

@Preview(name = "Obrazovka — prázdný seznam", showBackground = true)
@Composable
private fun SeznamMestObsahPrazdnaPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = emptyList()),
            onMestoKliknuto = {},
            onPridejMesto = { true },
            onZrusChybu = {},
            onSmazatMesto = {}
        )
    }
}

@Preview(name = "Obrazovka — chyba duplicity", showBackground = true)
@Composable
private fun SeznamMestObsahChybaPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkovaMesta, jeDuplikat = true),
            onMestoKliknuto = {},
            onPridejMesto = { false },
            onZrusChybu = {},
            onSmazatMesto = {},
            vychoziRozepsanyNazev = "Zlín"
        )
    }
}
