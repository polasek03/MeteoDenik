package com.example.meteodenik.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MestoDao {

    /** Čtení přes Flow; Room sám vydá novou hodnotu po každé změně dotčených tabulek. */
    @Transaction
    @Query("SELECT * FROM mesta ORDER BY nazev")
    fun sledujMestaSMerenimi(): Flow<List<MestoSMerenimi>>

    /** Jednorázové čtení pro obnovu v Repository. */
    @Query("SELECT * FROM mesta ORDER BY nazev")
    suspend fun nactiMesta(): List<MestoEntity>

    /** IGNORE při duplicitním názvu tiše neprovede zápis a vrátí -1. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun vlozMesto(mesto: MestoEntity): Long

    @Upsert
    suspend fun ulozZaznam(zaznam: ZaznamEntity)

    @Delete
    suspend fun smazMesto(mesto: MestoEntity)

    // ── Metody pro MestaProvider ────────────────────────────────────────────────
    // Blokující místo suspend: rozhraní ContentProvideru je synchronní a musí vrátit
    // Cursor/výsledek okamžitě. Z cizího procesu běží na vlákně Binder poolu a z naší
    // aplikace je voláme na Dispatchers.IO (z hlavního vlákna by je Room odmítl).

    @Query(
        """
        SELECT m.id AS id, m.nazev AS nazev, m.zem_sirka AS sirka, m.zem_delka AS delka,
               (SELECT z.teplota_c FROM zaznamy z
                 WHERE z.mesto_id = m.id
                 ORDER BY z.zmereno_v DESC LIMIT 1) AS teplota
        FROM mesta m
        ORDER BY m.nazev
        """
    )
    fun mestaProProvider(): List<MestoProProvider>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun vlozMestoBlokujici(mesto: MestoEntity): Long

    @Query("DELETE FROM mesta WHERE id = :id")
    fun smazMestoBlokujici(id: Int): Int
}
