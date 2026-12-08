package com.example.meteodenik.ui.mesta

/**
 * Stav UI pro sekci týdenní historie teplot.
 */
data class HistorieUiState(
    val nacitaSe: Boolean = false,
    val hodnoty: List<Double> = emptyList(),
    val chyba: String? = null
)
