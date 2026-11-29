package com.example.meteodenik.data

import android.util.Log
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.format.DateTimeParseException
import kotlin.coroutines.cancellation.CancellationException

private const val TAG = "Sit"

/** Jediné místo v aplikaci, kde se chytají síťové a deserializační výjimky. */
internal suspend fun <T> bezpecneVolani(blok: suspend () -> T): VysledekSite<T> =
    try {
        VysledekSite.Uspech(blok())
    } catch (e: CancellationException) {
        throw e
    } catch (e: UnknownHostException) {
        Log.w(TAG, "Síťové volání selhalo: ${e::class.simpleName}: ${e.message}", e)
        VysledekSite.Selhani(DuvodSelhani.BEZ_PRIPOJENI)
    } catch (e: SocketTimeoutException) {
        Log.w(TAG, "Síťové volání selhalo: ${e::class.simpleName}: ${e.message}", e)
        VysledekSite.Selhani(DuvodSelhani.SERVER_NEODPOVIDA)
    } catch (e: HttpException) {
        Log.w(TAG, "Síťové volání selhalo: HttpException(${e.code()}): ${e.message}", e)
        VysledekSite.Selhani(
            when {
                e.code() == 429 -> DuvodSelhani.PRILIS_MNOHO_DOTAZU
                e.code() in 400..499 -> DuvodSelhani.CHYBA_POZADAVKU
                else -> DuvodSelhani.CHYBA_SERVERU
            }
        )
    } catch (e: SerializationException) {
        Log.w(TAG, "Síťové volání selhalo: ${e::class.simpleName}: ${e.message}", e)
        VysledekSite.Selhani(DuvodSelhani.NEPLATNA_ODPOVED)
    } catch (e: DateTimeParseException) {
        Log.w(TAG, "Síťové volání selhalo: ${e::class.simpleName}: ${e.message}", e)
        VysledekSite.Selhani(DuvodSelhani.NEPLATNA_ODPOVED)
    } catch (e: IOException) {
        Log.w(TAG, "Síťové volání selhalo: ${e::class.simpleName}: ${e.message}", e)
        VysledekSite.Selhani(DuvodSelhani.JINA_CHYBA_SITE)
    }
