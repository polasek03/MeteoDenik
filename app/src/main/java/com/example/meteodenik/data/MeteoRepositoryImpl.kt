package com.example.meteodenik.data

import com.example.meteodenik.data.local.MestoDao
import com.example.meteodenik.data.local.MestoEntity
import com.example.meteodenik.data.local.doDomeny
import com.example.meteodenik.data.remote.GeoApi
import com.example.meteodenik.data.remote.MeteoApi
import com.example.meteodenik.data.remote.toDomain
import com.example.meteodenik.model.MeteoZaznam
import com.example.meteodenik.model.Mesto
import com.example.meteodenik.model.MestoSPocasim
import com.example.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MeteoRepositoryImpl @Inject constructor(
    private val dao: MestoDao,
    private val meteoApi: MeteoApi,
    private val geoApi: GeoApi
) : MeteoRepository {

    private data class ZaznamVCache(val zaznam: MeteoZaznam, val stazenoV: Long)

    private val cache = ConcurrentHashMap<Int, ZaznamVCache>()

    override fun sledujMesta(): Flow<List<MestoSPocasim>> =
        dao.sledujMestaSMerenimi().map { radky -> radky.map { it.doDomeny() } }

    override suspend fun pridejMesto(nalezene: NalezeneMesto): Boolean {
        val vlozeneId = dao.vlozMesto(
            MestoEntity(
                nazev = nalezene.nazev,
                sirka = nalezene.sirka,
                delka = nalezene.delka
            )
        )
        return vlozeneId != -1L
    }

    override suspend fun smazMesto(mesto: Mesto) {
        dao.smazMesto(
            MestoEntity(
                id = mesto.id,
                nazev = mesto.nazev,
                sirka = mesto.sirka,
                delka = mesto.delka
            )
        )
        cache.remove(mesto.id)
    }

    override suspend fun aktualniPocasi(
        mesto: Mesto,
        vynutitObnovu: Boolean
    ): VysledekSite<MeteoZaznam> {
        val ulozene = cache[mesto.id]
        val jeSvezi = ulozene != null &&
            System.currentTimeMillis() - ulozene.stazenoV < PLATNOST_CACHE_MS
        if (!vynutitObnovu && ulozene != null && jeSvezi) {
            return VysledekSite.Uspech(ulozene.zaznam)
        }
        val vysledek = bezpecneVolani {
            meteoApi.aktualniPocasi(sirka = mesto.sirka, delka = mesto.delka).toDomain()
        }
        if (vysledek is VysledekSite.Uspech) {
            cache[mesto.id] = ZaznamVCache(vysledek.data, System.currentTimeMillis())
        }
        return vysledek
    }

    override suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>> =
        bezpecneVolani {
            geoApi.najdiMesta(nazev = dotaz).results.map { it.toDomain() }
        }

    private companion object {
        const val PLATNOST_CACHE_MS = 10 * 60 * 1000L
    }
}
