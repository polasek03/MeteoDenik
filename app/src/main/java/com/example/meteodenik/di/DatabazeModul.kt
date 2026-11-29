package com.example.meteodenik.di

import android.content.Context
import android.util.Log
import androidx.room.Room
import com.example.meteodenik.data.local.MeteoDatabaze
import com.example.meteodenik.data.local.MestoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabazeModul {

    @Provides
    @Singleton
    fun poskytniDatabazi(@ApplicationContext context: Context): MeteoDatabaze {
        Log.d("DI", "Vytvářím instanci MeteoDatabaze")
        return Room.databaseBuilder(context, MeteoDatabaze::class.java, "meteo.db")
            // POUZE VE VÝVOJI: chybí-li migrace na novou verzi, databázi smaže a založí prázdnou.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    /** DAO není @Singleton — je to jen ukazatel do databáze, která singleton je. */
    @Provides
    fun poskytniMestoDao(databaze: MeteoDatabaze): MestoDao = databaze.mestoDao()
}
