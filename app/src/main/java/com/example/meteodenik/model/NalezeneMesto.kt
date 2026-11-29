package com.example.meteodenik.model

/**
 * Doménový model výsledku geokódování města.
 */
data class NalezeneMesto(
    val nazev: String,
    val kraj: String?,
    val stat: String?,
    val sirka: Double,
    val delka: Double
)
