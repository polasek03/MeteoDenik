package com.example.meteodenik.model

data class Mesto(
    val id: Int,
    val nazev: String,
    val teplotaC: Double? // null = teplotu ještě neznáme, doplní ji API v lekci 11
)
