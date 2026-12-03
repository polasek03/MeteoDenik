package com.example.meteodenik.ui.mesta

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.meteodenik.R
import com.example.meteodenik.model.MeteoZaznam
import com.example.meteodenik.model.Mesto
import com.example.meteodenik.model.MestoSPocasim
import com.example.meteodenik.model.StavPocasi
import com.example.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime

/**
 * Bezstavová karta jednoho města s kruhovou značkou, aktuální teplotou, popisem počasí a tlačítkem Smazat.
 */
@Composable
fun MestoKarta(
    radek: MestoSPocasim,
    onSmazat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mesto = radek.mesto
    val pocasi = radek.pocasi
    val smazatPopis = stringResource(R.string.mesto_smazat_popis, mesto.nazev)

    Card(modifier = modifier.fillMaxWidth()) {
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
                    text = if (pocasi != null) {
                        stringResource(
                            R.string.mesto_radek_pocasi,
                            pocasi.teplotaC,
                            stringResource(pocasi.stav.popis())
                        )
                    } else {
                        stringResource(R.string.teplota_chybi)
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

@Preview(name = "Karta města — světlá", showBackground = true)
@Preview(name = "Karta města — tmavá", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MestoKartaPreview() {
    MeteoDenikTheme {
        MestoKarta(
            radek = MestoSPocasim(
                mesto = Mesto(id = 1, nazev = "Zlín", sirka = 49.2265, delka = 17.6683),
                pocasi = MeteoZaznam(
                    cas = LocalDateTime.of(2026, 11, 29, 13, 15),
                    teplotaC = 24.3,
                    vlhkostProcent = 58,
                    rychlostVetruKmH = 12.4,
                    stav = StavPocasi.POLOJASNO
                )
            ),
            onSmazat = {}
        )
    }
}
