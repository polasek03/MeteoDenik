package com.example.meteodenik.data

import com.example.meteodenik.model.MeteoZaznam
import com.example.meteodenik.model.Mesto
import com.example.meteodenik.model.NalezeneMesto

interface MeteoRepository {
    /** Aktuální počasí pro dané město. Vrací doménový model, nikdy DTO. */
    suspend fun aktualniPocasi(mesto: Mesto, vynutitObnovu: Boolean = false): VysledekSite<MeteoZaznam>

    /** Vyhledání města podle názvu (geokódování). */
    suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>>
}
