package com.example.meteodenik.ui.mesta

import com.example.meteodenik.data.DuvodSelhani
import com.example.meteodenik.model.MestoSPocasim

/**
 * Neměnný stav obrazovky seznamu měst se staženým počasím a příznakem načítání či chyby.
 */
data class MestaUiState(
    val mesta: List<MestoSPocasim> = emptyList(),
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null,
    val chybaPridani: Int? = null
)
