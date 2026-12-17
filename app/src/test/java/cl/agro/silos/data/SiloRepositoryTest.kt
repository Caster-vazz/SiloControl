package cl.agro.silos.data

import cl.agro.silos.FakeTransactionRunner
import cl.agro.silos.emptyBody
import cl.agro.silos.jsonBody
import cl.agro.silos.network.GranjaDto
import cl.agro.silos.network.InventarioApiService
import cl.agro.silos.network.MovimientoDto
import cl.agro.silos.network.SiloDto
import cl.agro.silos.network.SiloRequest
import cl.agro.silos.notifications.Notifier
import cl.agro.silos.testSilo
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class SiloRepositoryTest {

    private val dao = mockk<SiloDao>(relaxed = true)
    private val api = mockk<InventarioApiService>()
    private val notifier = mockk<Notifier>(relaxed = true)
    private val repo = SiloRepository(dao, api, notifier, FakeTransactionRunner())

    private fun movimiento(id: Long = 7, tipo: String = "CONSUMO", kg: Double, nivel: Double, ts: Long = 500L) =
        MovimientoDto(id, 1, tipo, kg, nivel, ts)

    private fun siloDto(id: Long, nivel: Double, codigo: String = "S1-$id") =
        SiloDto(id, 1, codigo, 20_000.0, nivel, 100L)

    private fun stubRefresh(silos: List<SiloDto>, moves: List<MovimientoDto> = emptyList()) {
        coEvery { api.obtenerGranjas() } returns Response.success(listOf(GranjaDto(1, "Granja", "Maule", -35.4, -71.6)))
        coEvery { api.obtenerSilos() } returns Response.success(silos)
        coEvery { api.obtenerMovimientos() } returns Response.success(moves)
    }

    // ---------------- registrar movimientos ----------------

    @Test
    fun registrar_guarda_el_nivel_que_calcula_el_servidor_y_la_foto() = runTest {
        coEvery { dao.silo(1) } returns testSilo(current = 10_000.0)
        coEvery { api.registrarMovimiento(any()) } returns Response.success(movimiento(kg = 1_000.0, nivel = 9_000.0))

        val result = repo.register(1, MovementType.CONSUMO, 1_000.0, "content://foto")

        assertEquals(9_000.0, result.getOrNull()?.currentKg ?: 0.0, 0.001)
        coVerify { dao.update(match { it.currentKg == 9_000.0 && it.updatedAt == 500L }) }
        coVerify {
            dao.insertMovement(match { it.id == 7L && it.photoUri == "content://foto" && it.type == MovementType.CONSUMO })
        }
        coVerify(exactly = 0) { dao.insertAlert(any()) }
        verify(exactly = 0) { notifier.notifyCritical(any()) }
    }

    @Test
    fun al_pasar_a_critico_crea_alerta_y_notifica() = runTest {
        coEvery { dao.silo(1) } returns testSilo(current = 4_000.0)          // 20 %: advertencia
        coEvery { api.registrarMovimiento(any()) } returns Response.success(movimiento(kg = 2_000.0, nivel = 2_000.0)) // 10 %

        repo.register(1, MovementType.CONSUMO, 2_000.0)

        coVerify { dao.insertAlert(match { it.siloId == 1L && it.message.contains("crítico") }) }
        verify { notifier.notifyCritical(match { it.currentKg == 2_000.0 }) }
    }

    @Test
    fun si_ya_estaba_critico_no_repite_la_alerta() = runTest {
        coEvery { dao.silo(1) } returns testSilo(current = 2_000.0)
        coEvery { api.registrarMovimiento(any()) } returns Response.success(movimiento(kg = 500.0, nivel = 1_500.0))

        repo.register(1, MovementType.CONSUMO, 500.0)

        coVerify(exactly = 0) { dao.insertAlert(any()) }
        verify(exactly = 0) { notifier.notifyCritical(any()) }
    }

    @Test
    fun la_carga_suma_al_nivel() = runTest {
        coEvery { dao.silo(1) } returns testSilo(current = 5_000.0)
        coEvery { api.registrarMovimiento(match { it.tipo == "CARGA" && it.kg == 3_000.0 }) } returns
                Response.success(movimiento(tipo = "CARGA", kg = 3_000.0, nivel = 8_000.0))

        assertTrue(repo.register(1, MovementType.CARGA, 3_000.0).isSuccess)
    }

    @Test
    fun sin_conexion_no_modifica_la_base_local() = runTest {
        coEvery { dao.silo(1) } returns testSilo()
        coEvery { api.registrarMovimiento(any()) } throws IOException()

        val result = repo.register(1, MovementType.CONSUMO, 100.0)

        assertEquals("Sin conexión con el servidor", result.exceptionOrNull()?.message)
        coVerify(exactly = 0) { dao.update(any()) }
        coVerify(exactly = 0) { dao.insertMovement(any()) }
    }

    @Test
    fun el_error_del_servidor_se_entrega_a_la_pantalla() = runTest {
        coEvery { dao.silo(1) } returns testSilo()
        coEvery { api.registrarMovimiento(any()) } returns
                Response.error(403, jsonBody("""{"message":"No tienes permisos para esta acción"}"""))

        assertEquals("No tienes permisos para esta acción", repo.register(1, MovementType.CONSUMO, 100.0).exceptionOrNull()?.message)
    }

    @Test
    fun las_reglas_locales_se_validan_antes_de_llamar_al_servidor() = runTest {
        coEvery { dao.silo(1) } returns testSilo(current = 5_000.0, capacity = 20_000.0)
        coEvery { dao.silo(99) } returns null

        assertTrue(repo.register(1, MovementType.CONSUMO, 0.0).isFailure)
        assertEquals("La carga supera la capacidad del silo", repo.register(1, MovementType.CARGA, 16_000.0).exceptionOrNull()?.message)
        assertEquals("El silo no tiene esa cantidad de alimento", repo.register(1, MovementType.DESCARGA, 6_000.0).exceptionOrNull()?.message)
        assertEquals("Silo no encontrado", repo.register(99, MovementType.CONSUMO, 10.0).exceptionOrNull()?.message)
        coVerify(exactly = 0) { api.registrarMovimiento(any()) }
    }

    // ---------------- crear silo ----------------

    @Test
    fun crear_silo_envia_el_codigo_en_mayusculas_y_sincroniza() = runTest {
        coEvery { api.crearSilo(SiloRequest(1, "NUEVO-1", 20_000.0, 5_000.0)) } returns
                Response.success(siloDto(10, 5_000.0, "NUEVO-1"))
        stubRefresh(listOf(siloDto(10, 5_000.0, "NUEVO-1")))

        val result = repo.createSilo(1, " nuevo-1 ", 20_000.0, 5_000.0)

        assertEquals("NUEVO-1", result.getOrNull()?.code)
        coVerify { dao.upsertSilos(match { list -> list.any { it.id == 10L } }) }
    }

    @Test
    fun codigo_duplicado_devuelve_el_conflicto_del_servidor() = runTest {
        coEvery { api.crearSilo(any()) } returns
                Response.error(409, jsonBody("""{"message":"Ya existe un silo con el código S1-1"}"""))

        val result = repo.createSilo(1, "S1-1", 20_000.0, 0.0)

        assertEquals("Ya existe un silo con el código S1-1", result.exceptionOrNull()?.message)
        coVerify(exactly = 0) { dao.upsertSilo(any()) }
    }

    @Test
    fun si_la_sincronizacion_falla_igual_guarda_el_silo_creado() = runTest {
        coEvery { api.crearSilo(any()) } returns Response.success(siloDto(10, 0.0, "NUEVO-1"))
        coEvery { api.obtenerGranjas() } throws IOException()

        assertTrue(repo.createSilo(1, "NUEVO-1", 20_000.0, 0.0).isSuccess)
        coVerify { dao.upsertSilo(match { it.id == 10L }) }
    }

    // ---------------- editar y eliminar ----------------

    @Test
    fun editar_silo_actualiza_la_cache_con_la_respuesta_del_servidor() = runTest {
        coEvery { dao.silo(1) } returns testSilo(current = 10_000.0)
        coEvery { api.actualizarSilo(1, SiloRequest(2, "NUEVO", 25_000.0, 10_000.0)) } returns
                Response.success(SiloDto(1, 2, "NUEVO", 25_000.0, 10_000.0, 900L))

        val result = repo.updateSilo(1, 2, "nuevo", 25_000.0)

        assertEquals("NUEVO", result.getOrNull()?.code)
        coVerify { dao.upsertSilo(match { it.code == "NUEVO" && it.farmId == 2L && it.capacityKg == 25_000.0 }) }
    }

    @Test
    fun aumentar_la_capacidad_puede_dejar_el_silo_en_critico() = runTest {
        coEvery { dao.silo(1) } returns testSilo(current = 4_000.0, capacity = 20_000.0)   // 20 %
        coEvery { api.actualizarSilo(any(), any()) } returns
                Response.success(SiloDto(1, 1, "S1-1", 30_000.0, 4_000.0, 900L))            // 13,3 %

        repo.updateSilo(1, 1, "S1-1", 30_000.0)

        coVerify { dao.insertAlert(any()) }
        verify { notifier.notifyCritical(any()) }
    }

    @Test
    fun editar_un_silo_inexistente_falla_sin_llamar_al_servidor() = runTest {
        coEvery { dao.silo(5) } returns null
        assertEquals("Silo no encontrado", repo.updateSilo(5, 1, "X", 20_000.0).exceptionOrNull()?.message)
        coVerify(exactly = 0) { api.actualizarSilo(any(), any()) }
    }

    @Test
    fun editar_con_error_de_validacion_muestra_el_mensaje_del_servidor() = runTest {
        coEvery { dao.silo(1) } returns testSilo()
        coEvery { api.actualizarSilo(any(), any()) } returns
                Response.error(400, jsonBody("""{"message":"La capacidad no puede ser menor al nivel actual (10000 kg)"}"""))

        assertTrue(repo.updateSilo(1, 1, "S1-1", 1_000.0).exceptionOrNull()?.message!!.contains("nivel actual"))
        coVerify(exactly = 0) { dao.upsertSilo(any()) }
    }

    @Test
    fun eliminar_silo_lo_borra_del_servidor_y_de_la_cache() = runTest {
        coEvery { api.eliminarSilo(1) } returns Response.success<Void>(null)

        assertTrue(repo.deleteSilo(1).isSuccess)
        coVerify { dao.deleteSilo(1) }
    }

    @Test
    fun eliminar_sin_permiso_no_borra_la_cache() = runTest {
        coEvery { api.eliminarSilo(1) } returns Response.error(403, emptyBody())

        assertEquals("No tienes permisos para esta acción", repo.deleteSilo(1).exceptionOrNull()?.message)
        coVerify(exactly = 0) { dao.deleteSilo(any()) }
    }

    // ---------------- sincronizar ----------------

    @Test
    fun sincronizar_actualiza_la_cache_y_alerta_solo_los_silos_que_pasan_a_critico() = runTest {
        coEvery { dao.allSilos() } returns listOf(testSilo(id = 1, current = 10_000.0), testSilo(id = 3, current = 10_000.0))
        stubRefresh(
            silos = listOf(
                siloDto(1, 1_000.0),   // estaba normal -> ahora crítico  => alerta
                siloDto(2, 1_000.0),   // silo nuevo y crítico            => alerta
                siloDto(3, 15_000.0)   // sigue normal                    => nada
            ),
            moves = listOf(movimiento(kg = 100.0, nivel = 900.0))
        )

        assertTrue(repo.refresh().isSuccess)

        coVerify { dao.upsertFarms(match { it.single().name == "Granja" }) }
        coVerify { dao.deleteSilosNotIn(listOf(1L, 2L, 3L)) }
        coVerify { dao.insertMovementsIgnore(match { it.single().id == 7L }) }
        coVerify(exactly = 2) { dao.insertAlert(any()) }
        verify(exactly = 2) { notifier.notifyCritical(any()) }
    }

    @Test
    fun un_silo_que_ya_era_critico_no_vuelve_a_alertar() = runTest {
        coEvery { dao.allSilos() } returns listOf(testSilo(id = 1, current = 1_000.0))
        stubRefresh(listOf(siloDto(1, 900.0)))

        repo.refresh()

        coVerify(exactly = 0) { dao.insertAlert(any()) }
    }

    @Test
    fun sin_red_la_sincronizacion_falla_y_conserva_la_cache() = runTest {
        coEvery { api.obtenerGranjas() } throws IOException()

        assertEquals("Sin conexión con el servidor", repo.refresh().exceptionOrNull()?.message)
        coVerify(exactly = 0) { dao.upsertSilos(any()) }
    }

    @Test
    fun token_vencido_pide_volver_a_iniciar_sesion() = runTest {
        coEvery { api.obtenerGranjas() } returns Response.error(401, emptyBody())

        assertEquals("Sesión expirada. Vuelve a iniciar sesión", repo.refresh().exceptionOrNull()?.message)
    }

    @Test
    fun movimiento_con_tipo_desconocido_se_trata_como_consumo() {
        assertEquals(MovementType.CONSUMO, movimiento(tipo = "OTRO", kg = 1.0, nivel = 1.0).toEntity().type)
    }
}
