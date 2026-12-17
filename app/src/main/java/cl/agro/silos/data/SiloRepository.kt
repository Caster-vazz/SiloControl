package cl.agro.silos.data

import cl.agro.silos.network.InventarioApiService
import cl.agro.silos.network.MovimientoRequest
import cl.agro.silos.network.SiloRequest
import cl.agro.silos.network.safeCall
import cl.agro.silos.network.safeCallEmpty
import cl.agro.silos.notifications.Notifier

/**
 * Único punto de acceso a los datos. Los microservicios son la fuente de verdad y Room es la
 * caché local: la interfaz siempre lee de Room (funciona sin conexión) y las escrituras
 * (crear, editar, eliminar, registrar movimientos) pasan primero por el microservicio.
 */
class SiloRepository(
    private val dao: SiloDao,
    private val api: InventarioApiService,
    private val notifier: Notifier,
    private val tx: TransactionRunner
) {
    val farms get() = dao.farms()
    val silos get() = dao.silos()
    val alerts get() = dao.alerts()
    val unreadCount get() = dao.unreadAlerts()

    fun silo(id: Long) = dao.observeSilo(id)
    fun movements(id: Long) = dao.movements(id)
    fun consumptionSince(since: Long) = dao.consumptionSince(since)
    suspend fun markAlertRead(id: Long) = dao.markRead(id)
    suspend fun farmOfSilo(siloId: Long): Farm? = dao.farmOfSilo(siloId)

    /** Descarga granjas, silos y movimientos del servidor y actualiza la caché local. */
    suspend fun refresh(): Result<Unit> {
        val farms = safeCall { api.obtenerGranjas() }.getOrElse { return Result.failure(it) }
        val silos = safeCall { api.obtenerSilos() }.getOrElse { return Result.failure(it) }
        val moves = safeCall { api.obtenerMovimientos() }.getOrElse { return Result.failure(it) }

        val newlyCritical = tx.run {
            val previous = dao.allSilos().associateBy { it.id }
            val incoming = silos.map { it.toEntity() }

            dao.upsertFarms(farms.map { it.toEntity() })
            dao.upsertSilos(incoming)
            dao.deleteSilosNotIn(incoming.map { it.id })
            dao.insertMovementsIgnore(moves.map { it.toEntity() })

            val now = System.currentTimeMillis()
            incoming.filter { it.becameCriticalFrom(previous[it.id]) }
                .onEach { dao.insertAlert(criticalAlert(it, now)) }
        }
        newlyCritical.forEach { notifier.notifyCritical(it) }
        return Result.success(Unit)
    }

    /**
     * Registra una carga, descarga o consumo. El servidor aplica la regla y devuelve el nivel final;
     * luego se guarda en Room junto con la foto de evidencia (que solo existe en este celular).
     */
    suspend fun register(
        siloId: Long,
        type: MovementType,
        kg: Double,
        photoUri: String? = null
    ): Result<Silo> {
        if (kg <= 0) return fail("Ingresa una cantidad mayor a 0")
        val current = dao.silo(siloId) ?: return fail("Silo no encontrado")

        val projected = if (type == MovementType.CARGA) current.currentKg + kg else current.currentKg - kg
        if (projected > current.capacityKg) return fail("La carga supera la capacidad del silo")
        if (projected < 0) return fail("El silo no tiene esa cantidad de alimento")

        val movement = safeCall { api.registrarMovimiento(MovimientoRequest(siloId, type.name, kg)) }
            .getOrElse { return Result.failure(it) }

        val (updated, critical) = tx.run {
            val before = dao.silo(siloId) ?: current
            val after = before.copy(currentKg = movement.nivelResultanteKg, updatedAt = movement.timestamp)
            dao.update(after)
            dao.insertMovement(
                Movement(
                    id = movement.id,
                    siloId = siloId,
                    type = type,
                    kg = kg,
                    resultingKg = movement.nivelResultanteKg,
                    timestamp = movement.timestamp,
                    photoUri = photoUri
                )
            )
            val becameCritical = after.becameCriticalFrom(before)
            if (becameCritical) dao.insertAlert(criticalAlert(after, movement.timestamp))
            after to becameCritical
        }

        if (critical) notifier.notifyCritical(updated)
        return Result.success(updated)
    }

    /** Crea un silo en el servidor (solo supervisores) y lo refleja en la caché local. */
    suspend fun createSilo(farmId: Long, code: String, capacityKg: Double, initialKg: Double): Result<Silo> {
        val created = safeCall {
            api.crearSilo(SiloRequest(farmId, code.trim().uppercase(), capacityKg, initialKg))
        }.getOrElse { return Result.failure(it) }

        val silo = created.toEntity()
        // refresh trae también el movimiento inicial; si no hay red, se guarda al menos el silo
        if (refresh().isFailure) tx.run { dao.upsertSilo(silo) }
        return Result.success(silo)
    }

    /** Edita granja, código y capacidad. El nivel solo cambia mediante movimientos. */
    suspend fun updateSilo(id: Long, farmId: Long, code: String, capacityKg: Double): Result<Silo> {
        val before = dao.silo(id) ?: return fail("Silo no encontrado")
        val dto = safeCall {
            api.actualizarSilo(id, SiloRequest(farmId, code.trim().uppercase(), capacityKg, before.currentKg))
        }.getOrElse { return Result.failure(it) }

        val after = dto.toEntity()
        val critical = tx.run {
            dao.upsertSilo(after)
            val becameCritical = after.becameCriticalFrom(before)
            if (becameCritical) dao.insertAlert(criticalAlert(after, after.updatedAt))
            becameCritical
        }
        if (critical) notifier.notifyCritical(after)
        return Result.success(after)
    }

    /** Elimina el silo en el servidor y, si resulta, también de la caché local. */
    suspend fun deleteSilo(id: Long): Result<Unit> {
        safeCallEmpty { api.eliminarSilo(id) }.getOrElse { return Result.failure(it) }
        tx.run { dao.deleteSilo(id) }
        return Result.success(Unit)
    }

    private fun <T> fail(message: String): Result<T> = Result.failure(IllegalArgumentException(message))

    /** Un silo "pasa a crítico" cuando ahora es crítico y antes no existía o no lo era. */
    private fun Silo.becameCriticalFrom(old: Silo?) =
        status() == SiloStatus.CRITICO && old?.status() != SiloStatus.CRITICO

    private fun criticalAlert(silo: Silo, now: Long) = Alert(
        siloId = silo.id,
        timestamp = now,
        message = "Silo ${silo.code} en nivel crítico (${"%.1f".format(silo.percent())}%). Requiere reposición."
    )
}
