package com.example.meteodenik.data

import com.example.meteodenik.model.Mesto
import com.example.meteodenik.model.MestoSPocasim
import com.example.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.Flow

interface MeteoRepository {
    /** ČTENÍ: živý pohled do databáze Room. Nikdy nevolá síť. */
    fun sledujMesta(): Flow<List<MestoSPocasim>>

    /** OBNOVA: síť → zápis do databáze. null = úspěch, jinak důvod selhání. Data nevrací. */
    suspend fun obnovPocasi(vynutit: Boolean = false): DuvodSelhani?

    /** Uloží město do databáze; vrátí false, pokud město se stejným názvem už existuje. */
    suspend fun pridejMesto(nalezene: NalezeneMesto): Boolean

    /** Smaže město z databáze (kaskádově i jeho měření). */
    suspend fun smazMesto(mesto: Mesto)

    /** Vyhledání města podle názvu (geokódování). */
    suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>>
}
