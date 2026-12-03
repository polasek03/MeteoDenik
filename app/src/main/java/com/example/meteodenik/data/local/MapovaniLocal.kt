package com.example.meteodenik.data.local

import com.example.meteodenik.model.MeteoZaznam
import com.example.meteodenik.model.Mesto
import com.example.meteodenik.model.MestoSPocasim
import com.example.meteodenik.model.StavPocasi

fun MestoEntity.doDomeny() = Mesto(
    id = id,
    nazev = nazev,
    sirka = sirka,
    delka = delka
)

fun ZaznamEntity.doDomeny() = MeteoZaznam(
    cas = zmerenoV,
    teplotaC = teplotaC,
    vlhkostProcent = vlhkostProcent,
    rychlostVetruKmH = rychlostVetruKmH,
    stav = StavPocasi.entries.firstOrNull { it.name == kodStavu } ?: StavPocasi.NEZNAMY
)

fun MestoSMerenimi.doDomeny() = MestoSPocasim(
    mesto = mesto.doDomeny(),
    pocasi = mereni.maxByOrNull { it.zmerenoV }?.doDomeny()
)
