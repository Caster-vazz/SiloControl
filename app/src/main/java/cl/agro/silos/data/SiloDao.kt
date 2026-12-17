package cl.agro.silos.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SiloDao {

    // ---- Lectura (Flow: la interfaz se actualiza sola) ----
    @Query("SELECT * FROM farm ORDER BY name")
    fun farms(): Flow<List<Farm>>

    @Query("SELECT * FROM silo ORDER BY farmId, code")
    fun silos(): Flow<List<Silo>>

    @Query("SELECT * FROM silo WHERE id = :id")
    fun observeSilo(id: Long): Flow<Silo?>

    @Query("SELECT * FROM silo WHERE id = :id")
    suspend fun silo(id: Long): Silo?

    @Query("SELECT * FROM silo")
    suspend fun allSilos(): List<Silo>

    @Query("SELECT farm.* FROM farm INNER JOIN silo ON silo.farmId = farm.id WHERE silo.id = :siloId")
    suspend fun farmOfSilo(siloId: Long): Farm?

    @Query("SELECT * FROM movement WHERE siloId = :id ORDER BY timestamp DESC")
    fun movements(id: Long): Flow<List<Movement>>

    @Query("SELECT * FROM movement WHERE type = 'CONSUMO' AND timestamp >= :since")
    fun consumptionSince(since: Long): Flow<List<Movement>>

    @Query("SELECT * FROM alert ORDER BY timestamp DESC")
    fun alerts(): Flow<List<Alert>>

    @Query("SELECT COUNT(*) FROM alert WHERE isRead = 0")
    fun unreadAlerts(): Flow<Int>

    // ---- Escritura ----
    @Query("UPDATE alert SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: Long)

    @Upsert suspend fun upsertFarms(items: List<Farm>)
    @Upsert suspend fun upsertSilos(items: List<Silo>)
    @Upsert suspend fun upsertSilo(item: Silo)

    /** Conserva los movimientos ya guardados (con su foto local) y agrega solo los nuevos. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMovementsIgnore(items: List<Movement>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovement(item: Movement)

    @Insert suspend fun insertAlert(item: Alert)
    @Update suspend fun update(silo: Silo)

    @Query("DELETE FROM silo WHERE id NOT IN (:ids)")
    suspend fun deleteSilosNotIn(ids: List<Long>)

    @Query("DELETE FROM silo WHERE id = :id")
    suspend fun deleteSilo(id: Long)
}
