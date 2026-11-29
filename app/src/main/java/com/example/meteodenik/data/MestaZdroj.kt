package com.example.meteodenik.data

import com.example.meteodenik.model.Mesto
import com.example.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Seznam sledovaných měst, zatím jen v paměti. Teploty dodává MeteoRepository ze sítě.
 * V lekci 12 seznam převezme databáze Room.
 */
object MestaZdroj {

    private val _mesta = MutableStateFlow(
        listOf(
            Mesto(id = 1, nazev = "Zlín", sirka = 49.2265, delka = 17.6683),
            Mesto(id = 2, nazev = "Brno", sirka = 49.1951, delka = 16.6068),
            Mesto(id = 3, nazev = "Ostrava", sirka = 49.8209, delka = 18.2625)
        )
    )
    val mesta: StateFlow<List<Mesto>> = _mesta.asStateFlow()

    /** Přidá město nalezené geokódováním. */
    fun pridej(nalezene: NalezeneMesto) {
        _mesta.update { seznam ->
            val noveId = (seznam.maxOfOrNull { mesto -> mesto.id } ?: 0) + 1
            seznam + Mesto(
                id = noveId,
                nazev = nalezene.nazev,
                sirka = nalezene.sirka,
                delka = nalezene.delka
            )
        }
    }

    fun podleId(id: Int): Mesto? = _mesta.value.firstOrNull { mesto -> mesto.id == id }
}
