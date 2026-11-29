package com.example.meteodenik.ui.mesta

import com.example.meteodenik.data.DuvodSelhani
import com.example.meteodenik.model.MeteoZaznam
import com.example.meteodenik.model.Mesto

data class MestoSPocasim(
    val mesto: Mesto,
    val pocasi: MeteoZaznam? = null
)

/**
 * Neměnný stav obrazovky seznamu měst se staženým počasím a příznakem načítání či chyby.
 */
data class MestaUiState(
    val mesta: List<MestoSPocasim> = emptyList(),
    val vybraneMestoId: Int? = null,
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null
)
