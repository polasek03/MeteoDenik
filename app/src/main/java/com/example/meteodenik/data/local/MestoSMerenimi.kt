package com.example.meteodenik.data.local

import androidx.room.Embedded
import androidx.room.Relation

/** Datový přenosový objekt pro relaci město → jeho uložená měření (není @Entity). */
data class MestoSMerenimi(
    @Embedded val mesto: MestoEntity,
    @Relation(parentColumn = "id", entityColumn = "mesto_id")
    val mereni: List<ZaznamEntity>
)
