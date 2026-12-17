package cl.agro.silos.data

import androidx.room.RoomDatabase
import androidx.room.withTransaction

/** Abstrae la transacción de Room para poder probar el repositorio con pruebas unitarias. */
interface TransactionRunner {
    suspend fun <T> run(block: suspend () -> T): T
}

class RoomTransactionRunner(private val db: RoomDatabase) : TransactionRunner {
    override suspend fun <T> run(block: suspend () -> T): T = db.withTransaction { block() }
}
