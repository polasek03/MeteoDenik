package com.example.meteodenik.data.provider

import android.net.Uri
import com.example.meteodenik.BuildConfig

/**
 * Veřejný kontrakt MestaProvideru (authority, URI, názvy sloupců a MIME typy).
 */
object MestaKontrakt {
    const val AUTHORITY = "${BuildConfig.APPLICATION_ID}.provider"
    const val CESTA_MESTA = "mesta"

    val URI_MESTA: Uri = Uri.parse("content://$AUTHORITY/$CESTA_MESTA")

    const val SLOUPEC_ID = "_id"
    const val SLOUPEC_NAZEV = "nazev"
    const val SLOUPEC_SIRKA = "sirka"
    const val SLOUPEC_DELKA = "delka"
    const val SLOUPEC_TEPLOTA = "teplota"

    const val TYP_SEZNAM = "vnd.android.cursor.dir/vnd.${BuildConfig.APPLICATION_ID}.mesto"
    const val TYP_JEDEN = "vnd.android.cursor.item/vnd.${BuildConfig.APPLICATION_ID}.mesto"
}
