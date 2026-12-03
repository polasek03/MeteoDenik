package com.example.meteodenik.data

import android.util.Log
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import kotlin.random.Random

/**
 * Zdroj simulující blokující načtení týdenní historie teplot na IO dispatcheru (main-safe).
 */
class HistorieZdroj @Inject constructor(
    @Named("io") private val ioDispatcher: CoroutineDispatcher
) {
    /**
     * Načte sedm denních teplot pro zadané město mimo hlavní vlákno.
     */
    suspend fun tydenniHistorie(nazevMesta: String): List<Double> = withContext(ioDispatcher) {
        Log.d(TAG, "HistorieZdroj začátek ($nazevMesta): ${Thread.currentThread().name}")
        try {
            Thread.sleep(2000)
            if (Random.nextInt(4) == 0) error("Historie není k dispozici")
            List(7) { Random.nextDouble(-5.0, 28.0) }
        } finally {
            Log.d(TAG, "HistorieZdroj konec ($nazevMesta): ${Thread.currentThread().name}")
        }
    }

    private companion object {
        const val TAG = "Vlakna"
    }
}
