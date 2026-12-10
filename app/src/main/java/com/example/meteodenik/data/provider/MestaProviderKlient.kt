package com.example.meteodenik.data.provider

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Položka města načtená klientem přes ContentResolver z MestaProvideru.
 */
data class MestoZProvideru(
    val id: Long,
    val nazev: String,
    val teplota: Double?
)

/**
 * Datový klient pro dotazování MestaProvideru přes ContentResolver na IO dispatcheru.
 */
@Singleton
class MestaProviderKlient @Inject constructor(
    @ApplicationContext private val context: Context,
    @Named("io") private val ioDispatcher: CoroutineDispatcher
) {
    /** Přečte seznam nebo jedno město zadané content:// URI pomocí ContentResolveru. */
    suspend fun precti(uri: Uri): List<MestoZProvideru> = withContext(ioDispatcher) {
        val vysledek = mutableListOf<MestoZProvideru>()
        context.contentResolver.query(
            uri,
            arrayOf(
                MestaKontrakt.SLOUPEC_ID,
                MestaKontrakt.SLOUPEC_NAZEV,
                MestaKontrakt.SLOUPEC_TEPLOTA
            ),
            null,
            null,
            "${MestaKontrakt.SLOUPEC_NAZEV} ASC"
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getLong(0)
                val nazev = cursor.getString(1)
                val teplota = if (cursor.isNull(2)) null else cursor.getDouble(2)
                vysledek += MestoZProvideru(id = id, nazev = nazev, teplota = teplota)
            }
        }
        vysledek
    }

    /** Zjistí MIME typ pro dané URI z ContentProvideru. */
    suspend fun zjistiTyp(uri: Uri): String? = withContext(ioDispatcher) {
        context.contentResolver.getType(uri)
    }
}
