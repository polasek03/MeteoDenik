package com.example.meteodenik.data

import com.example.meteodenik.model.MeteoZaznam
import com.example.meteodenik.model.Mesto
import com.example.meteodenik.model.MestoSPocasim
import com.example.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.Flow

interface MeteoRepository {
    /** Živý pohled na uložená města z databáze Room. */
    fun sledujMesta(): Flow<List<MestoSPocasim>>

    /** Uloží město do databáze; vrátí false, pokud město se stejným názvem už existuje. */
    suspend fun pridejMesto(nalezene: NalezeneMesto): Boolean

    /** Smaže město z databáze (kaskádově i jeho měření). */
    suspend fun smazMesto(mesto: Mesto)

    /** Aktuální počasí pro dané město. Vrací doménový model, nikdy DTO. */
    suspend fun aktualniPocasi(mesto: Mesto, vynutitObnovu: Boolean = false): VysledekSite<MeteoZaznam>

    /** Vyhledání města podle názvu (geokódování). */
    suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>>
}
