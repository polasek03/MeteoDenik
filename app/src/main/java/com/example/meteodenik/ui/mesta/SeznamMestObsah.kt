package com.example.meteodenik.ui.mesta

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.meteodenik.model.MeteoZaznam
import com.example.meteodenik.model.Mesto
import com.example.meteodenik.model.StavPocasi
import com.example.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime

/**
 * Bezstavový obsah obrazovky seznamu měst se stavem načítání a klikatelným seznamem.
 */
@Composable
fun SeznamMestObsah(
    stav: MestaUiState,
    onMestoKliknuto: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        if (stav.nacitaSe) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = stav.mesta,
                key = { radek -> radek.mesto.id }
            ) { radek ->
                MestoKarta(
                    radek = radek,
                    vybrane = radek.mesto.id == stav.vybraneMestoId,
                    modifier = Modifier.clickable { onMestoKliknuto(radek.mesto.id) }
                )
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
                    ),
                    MestoSPocasim(
                        mesto = Mesto(3, "Ostrava", 49.8209, 18.2625),
                        pocasi = null
                    )
                ),
                vybraneMestoId = 1,
                nacitaSe = false
            ),
            onMestoKliknuto = {}
        )
    }
}

@Preview(name = "Seznam — načítání", showBackground = true)
@Composable
private fun SeznamMestObsahNacitaniPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(
                mesta = listOf(
                    MestoSPocasim(Mesto(1, "Zlín", 49.2265, 17.6683)),
                    MestoSPocasim(Mesto(2, "Brno", 49.1951, 16.6068))
                ),
                nacitaSe = true
            ),
            onMestoKliknuto = {}
        )
    }
}
