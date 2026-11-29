package com.example.meteodenik.data

import com.example.meteodenik.data.local.MestoDao
import com.example.meteodenik.data.local.MestoEntity
import com.example.meteodenik.data.local.ZaznamEntity
import com.example.meteodenik.data.local.doDomeny
import com.example.meteodenik.data.remote.GeoApi
import com.example.meteodenik.data.remote.MeteoApi
import com.example.meteodenik.data.remote.toDomain
import com.example.meteodenik.model.Mesto
import com.example.meteodenik.model.MestoSPocasim
import com.example.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MeteoRepositoryImpl @Inject constructor(
    private val dao: MestoDao,
    private val meteoApi: MeteoApi,
    private val geoApi: GeoApi
) : MeteoRepository {

    override fun sledujMesta(): Flow<List<MestoSPocasim>> =
        dao.sledujMestaSMerenimi().map { radky -> radky.map { it.doDomeny() } }

    override suspend fun obnovPocasi(vynutit: Boolean): DuvodSelhani? {
        var prvniChyba: DuvodSelhani? = null
        for (mesto in dao.nactiMesta()) {
            when (val vysledek = bezpecneVolani {
                meteoApi.aktualniPocasi(sirka = mesto.sirka, delka = mesto.delka).toDomain()
            }) {
                is VysledekSite.Uspech -> {
                    val zaznam = vysledek.data
                    dao.ulozZaznam(
                        ZaznamEntity(
                            mestoId = mesto.id,
                            zmerenoV = zaznam.cas,
                            teplotaC = zaznam.teplotaC,
                            vlhkostProcent = zaznam.vlhkostProcent,
                            rychlostVetruKmH = zaznam.rychlostVetruKmH,
                            kodStavu = zaznam.stav.name
                        )
                    )
                }
                is VysledekSite.Selhani -> {
                    if (prvniChyba == null) prvniChyba = vysledek.duvod
                }
            }
        }
        return prvniChyba
    }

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
    }

    override suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>> =
        bezpecneVolani {
            geoApi.najdiMesta(nazev = dotaz).results.map { it.toDomain() }
        }
}
