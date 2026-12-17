package cl.agro.silos.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class SiloStatus { NORMAL, ADVERTENCIA, CRITICO }
enum class MovementType { CARGA, DESCARGA, CONSUMO }
enum class Role { OPERARIO, SUPERVISOR, JEFATURA, CLIENTE }

@Entity(tableName = "farm")
data class Farm(
    @PrimaryKey val id: Long,
    val name: String,
    val region: String,
    val latitude: Double = 0.0,    // para consultar el clima de la granja (API externa)
    val longitude: Double = 0.0
)

@Entity(
    tableName = "silo",
    foreignKeys = [ForeignKey(Farm::class, ["id"], ["farmId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("farmId")]
)
data class Silo(
    @PrimaryKey val id: Long,
    val farmId: Long,
    val code: String,
    val capacityKg: Double,
    val currentKg: Double,
    val updatedAt: Long
)

@Entity(
    tableName = "movement",
    foreignKeys = [ForeignKey(Silo::class, ["id"], ["siloId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("siloId")]
)
data class Movement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siloId: Long,
    val type: MovementType,
    val kg: Double,
    val resultingKg: Double,
    val timestamp: Long,
    val photoUri: String? = null   // evidencia tomada con la cámara (recurso nativo)
)

@Entity(
    tableName = "alert",
    foreignKeys = [ForeignKey(Silo::class, ["id"], ["siloId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("siloId")]
)
data class Alert(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val siloId: Long,
    val message: String,
    val timestamp: Long,
    val isRead: Boolean = false
)

/** Umbrales de negocio: única fuente de verdad (Crítico < 15 %, Advertencia < 30 %). */
object SiloThresholds {
    const val CRITICAL_PERCENT = 15.0
    const val WARNING_PERCENT = 30.0

    fun statusFor(percent: Double): SiloStatus = when {
        percent < CRITICAL_PERCENT -> SiloStatus.CRITICO
        percent < WARNING_PERCENT -> SiloStatus.ADVERTENCIA
        else -> SiloStatus.NORMAL
    }
}

fun Silo.percent(): Double = if (capacityKg > 0) currentKg / capacityKg * 100 else 0.0

fun Silo.status(): SiloStatus = SiloThresholds.statusFor(percent())