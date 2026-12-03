package com.example.meteodenik.prace

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.meteodenik.data.HistorieZdroj
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

/**
 * Periodický worker pro stažení týdenní historie teplot zadaného města.
 */
@HiltWorker
class HistorieWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted parametry: WorkerParameters,
    private val zdroj: HistorieZdroj
) : CoroutineWorker(appContext, parametry) {

    override suspend fun doWork(): Result {
        val nazevMesta = inputData.getString(KLIC_MESTO) ?: VYCHOZI_MESTO
        return try {
            val hodnoty = zdroj.tydenniHistorie(nazevMesta)
            Log.i(TAG, "Historie pro $nazevMesta stažena: ${hodnoty.size} dnů (pokus ${runAttemptCount + 1})")
            Result.success(workDataOf(KLIC_POCET_DNU to hodnoty.size))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Stažení historie pro $nazevMesta selhalo (pokus ${runAttemptCount + 1}): ${e.message}")
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure(workDataOf(KLIC_CHYBA to e.message.orEmpty()))
            }
        }
    }

    companion object {
        const val TAG = "HistorieWorker"
        const val KLIC_MESTO = "mesto"
        const val KLIC_POCET_DNU = "pocetDnu"
        const val KLIC_CHYBA = "chyba"
        const val VYCHOZI_MESTO = "Zlín"
    }
}
