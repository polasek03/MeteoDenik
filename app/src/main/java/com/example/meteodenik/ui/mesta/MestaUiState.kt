package com.example.meteodenik.ui.mesta

import com.example.meteodenik.model.Mesto

/**
 * Neměnný stav obrazovky seznamu měst.
 */
data class MestaUiState(
    val mesta: List<Mesto> = emptyList(),
    val vybraneMestoId: Int? = null,
    val jeDuplikat: Boolean = false,
    val nacitaSe: Boolean = false,
    val chyba: Int? = null
)
