package com.example.meteodenik.ui.mesta

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.meteodenik.R
import com.example.meteodenik.data.DuvodSelhani
import com.example.meteodenik.model.MeteoZaznam
import com.example.meteodenik.model.Mesto
import com.example.meteodenik.model.MestoSPocasim
import com.example.meteodenik.model.StavPocasi
import com.example.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime

/**
 * Bezstavový obsah obrazovky seznamu měst se stavem načítání, chybovým pruhem,
 * formulářem pro přidání města do Room a seznamem měst.
 */
@Composable
fun SeznamMestObsah(
    stav: MestaUiState,
    onPridatMesto: (String) -> Unit,
    onZrusChybuPridani: () -> Unit,
    onSmazatMesto: (Mesto) -> Unit,
    onZkusitZnovu: () -> Unit,
    onMestoKliknuto: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Rozepsaný název patří jednomu vstupnímu poli, proto zůstává v UI v rememberSaveable.
    var rozepsanyNazev by rememberSaveable { mutableStateOf("") }
    var predchoziPocet by remember { mutableIntStateOf(stav.mesta.size) }

    LaunchedEffect(stav.mesta.size) {
        if (stav.mesta.size > predchoziPocet) {
            rozepsanyNazev = ""
        }
        predchoziPocet = stav.mesta.size
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (stav.nacitaSe) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        val duvod = stav.chyba
        if (duvod != null) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(duvod.textProUzivatele()),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(onClick = onZkusitZnovu) {
                        Text(text = stringResource(R.string.akce_zkusit_znovu))
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val chybaPridaniRes = stav.chybaPridani
            OutlinedTextField(
                value = rozepsanyNazev,
                onValueChange = {
                    rozepsanyNazev = it
                    onZrusChybuPridani()
                },
                label = { Text(text = stringResource(R.string.mesto_pole_label)) },
                singleLine = true,
                isError = chybaPridaniRes != null,
                supportingText = if (chybaPridaniRes != null) {
                    { Text(text = stringResource(chybaPridaniRes)) }
                } else {
                    null
                },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = { onPridatMesto(rozepsanyNazev) },
                enabled = rozepsanyNazev.isNotBlank() && !stav.nacitaSe
            ) {
                Text(text = stringResource(R.string.mesto_pridat))
            }
        }
        if (stav.mesta.isEmpty()) {
            Text(
                text = stringResource(R.string.mesta_prazdno),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = stav.mesta,
                    key = { radek -> radek.mesto.id }
                ) { radek ->
                    MestoKarta(
                        radek = radek,
                        onSmazat = { onSmazatMesto(radek.mesto) },
                        modifier = Modifier.clickable { onMestoKliknuto(radek.mesto.id) }
                    )
                }
            }
        }
    }
}

@Preview(name = "Seznam — načteno (světlý)", showBackground = true)
@Preview(name = "Seznam — načteno (tmavý)", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SeznamMestObsahPreview() {
    val cas = LocalDateTime.of(2026, 11, 29, 13, 15)
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(
                mesta = listOf(
                    MestoSPocasim(
                        mesto = Mesto(1, "Zlín", 49.2265, 17.6683),
                        pocasi = MeteoZaznam(cas, 24.3, 55, 10.2, StavPocasi.POLOJASNO)
                    ),
                    MestoSPocasim(
                        mesto = Mesto(2, "Brno", 49.1951, 16.6068),
                        pocasi = MeteoZaznam(cas, 23.1, 60, 14.0, StavPocasi.JASNO)
                    )
                ),
                nacitaSe = false
            ),
            onPridatMesto = {},
            onZrusChybuPridani = {},
            onSmazatMesto = {},
            onZkusitZnovu = {},
            onMestoKliknuto = {}
        )
    }
}

@Preview(name = "Seznam — prázdný", showBackground = true)
@Composable
private fun SeznamMestObsahPrazdnyPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = emptyList()),
            onPridatMesto = {},
            onZrusChybuPridani = {},
            onSmazatMesto = {},
            onZkusitZnovu = {},
            onMestoKliknuto = {}
        )
    }
}

@Preview(name = "Seznam — chyba se zachovanými daty", showBackground = true)
@Composable
private fun SeznamMestObsahChybaPreview() {
    val cas = LocalDateTime.of(2026, 11, 29, 13, 15)
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(
                mesta = listOf(
                    MestoSPocasim(
                        mesto = Mesto(1, "Zlín", 49.2265, 17.6683),
                        pocasi = MeteoZaznam(cas, 24.3, 55, 10.2, StavPocasi.POLOJASNO)
                    )
                ),
                chyba = DuvodSelhani.BEZ_PRIPOJENI
            ),
            onPridatMesto = {},
            onZrusChybuPridani = {},
            onSmazatMesto = {},
            onZkusitZnovu = {},
            onMestoKliknuto = {}
        )
    }
}
