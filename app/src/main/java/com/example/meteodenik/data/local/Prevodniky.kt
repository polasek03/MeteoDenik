package com.example.meteodenik.data.local

import androidx.room.TypeConverter
import java.time.LocalDateTime

class Prevodniky {
    /** Ukládáme jako ISO-8601 text, který se v SQLite řadí stejně jako čas. */
    @TypeConverter
    fun casNaText(cas: LocalDateTime?): String? = cas?.toString()

    @TypeConverter
    fun textNaCas(text: String?): LocalDateTime? = text?.let(LocalDateTime::parse)
}
