package com.example.meteodenik.data

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.meteodenik.model.MestoSPocasim
import java.io.File

/**
 * Export seznamu měst s posledními teplotami do CSV v privátním úložišti a příprava sdílení přes FileProvider.
 */
object CsvExport {

    const val NAZEV_SOUBORU = "meteodenik.csv"
    private const val ADRESAR_EXPORT = "export"

    /**
     * Zapíše CSV (UTF-8 s BOM, středník) do files/export/ a vrátí content:// URI z FileProvideru.
     */
    fun vytvorCsv(context: Context, mesta: List<MestoSPocasim>): Uri {
        val slozka = File(context.filesDir, ADRESAR_EXPORT).apply { mkdirs() }
        val soubor = File(slozka, NAZEV_SOUBORU)

        soubor.bufferedWriter(Charsets.UTF_8).use { out ->
            out.write("\uFEFF")
            out.write("id;mesto;teplota\n")
            mesta.forEach { (mesto, pocasi) ->
                val teplota = pocasi?.teplotaC?.toString() ?: ""
                val nazev = "\"${mesto.nazev.replace("\"", "\"\"")}\""
                out.write("${mesto.id};$nazev;$teplota\n")
            }
        }

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            soubor
        )
    }

    /**
     * Vytvoří intent pro sdílení exportovaného CSV s dočasným právem ke čtení.
     */
    fun sdilejIntent(uri: Uri, predmet: String = "Export MeteoDeníku"): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, predmet)
            clipData = ClipData.newRawUri(null, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
}
