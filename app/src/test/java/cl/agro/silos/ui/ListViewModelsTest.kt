package cl.agro.silos.ui

import cl.agro.silos.MainDispatcherRule
import cl.agro.silos.data.Alert
import cl.agro.silos.data.Farm
import cl.agro.silos.data.Movement
import cl.agro.silos.data.MovementType
import cl.agro.silos.data.SiloRepository
import cl.agro.silos.data.SiloStatus
import cl.agro.silos.network.ApiException
import cl.agro.silos.testSilo
import cl.agro.silos.ui.alerts.AlertsViewModel
import cl.agro.silos.ui.silos.SilosViewModel
import cl.agro.silos.ui.summary.SummaryViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListViewModelsTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<SiloRepository>()
    private val farms = listOf(Farm(1, "Granja A", "Maule"), Farm(2, "Granja B", "Metropolitana"))
    private val silos = listOf(
        testSilo(id = 1, farmId = 1, code = "A-1", capacity = 20_000.0, current = 4_000.0),   // 20 %  advertencia
        testSilo(id = 2, farmId = 1, code = "A-2", capacity = 20_000.0, current = 2_000.0),   // 10 %  crítico
        testSilo(id = 3, farmId = 2, code = "B-1", capacity = 30_000.0, current = 30_000.0)   // 100 % normal
    )

    // ---------------- SilosViewModel ----------------

    private fun silosVm(refresh: Result<Unit> = Result.success(Unit)): SilosViewModel {
        every { repo.farms } returns flowOf(farms)
        every { repo.silos } returns flowOf(silos)
        coEvery { repo.refresh() } returns refresh
        return SilosViewModel(repo)
    }

    @Test
    fun agrupa_los_silos_por_granja() = runTest {
        val vm = silosVm()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect { } }

        val state = vm.state.value
        assertEquals(listOf(2, 1), state.groups.map { it.silos.size })
        assertEquals("Granja A", state.groups.first().farm.name)
        assertFalse(state.loading)
        assertNull(state.syncError)
    }

    @Test
    fun el_filtro_deja_solo_los_silos_del_estado_elegido() = runTest {
        val vm = silosVm()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect { } }

        vm.onFilter(SiloStatus.CRITICO)

        val visibles = vm.state.value.groups.flatMap { it.silos }
        assertEquals(listOf("A-2"), visibles.map { it.code })
        vm.onFilter(null)
        assertEquals(3, vm.state.value.groups.sumOf { it.silos.size })
    }

    @Test
    fun si_falla_la_sincronizacion_conserva_los_datos_y_muestra_el_error() = runTest {
        val vm = silosVm(Result.failure(ApiException(0, "Sin conexión con el servidor")))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect { } }

        assertEquals("Sin conexión con el servidor", vm.state.value.syncError)
        assertEquals(3, vm.state.value.groups.sumOf { it.silos.size })
    }

    @Test
    fun actualizar_vuelve_a_pedir_los_datos_al_servidor() = runTest {
        val vm = silosVm()
        vm.refresh()
        coVerify(atLeast = 2) { repo.refresh() }   // una al iniciar y otra al actualizar
    }

    // ---------------- SummaryViewModel ----------------

    @Test
    fun el_resumen_calcula_totales_estados_y_consumo_por_granja() = runTest {
        every { repo.farms } returns flowOf(farms)
        every { repo.silos } returns flowOf(silos)
        every { repo.consumptionSince(any()) } returns flowOf(
            listOf(
                Movement(1, 1, MovementType.CONSUMO, 500.0, 3_500.0, 1L),
                Movement(2, 2, MovementType.CONSUMO, 300.0, 1_700.0, 1L),
                Movement(3, 3, MovementType.CONSUMO, 200.0, 29_800.0, 1L)
            )
        )
        val vm = SummaryViewModel(repo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect { } }

        val s = vm.state.value
        assertEquals(36_000.0, s.currentKg, 0.001)
        assertEquals(70_000.0, s.capacityKg, 0.001)
        assertEquals(1, s.normal)
        assertEquals(1, s.warning)
        assertEquals(1, s.critical)
        assertEquals(1_000.0, s.consumption7dKg, 0.001)

        val granjaA = s.farms.first { it.farm.id == 1L }
        assertEquals(2, granjaA.siloCount)
        assertEquals(1, granjaA.critical)
        assertEquals(800.0, granjaA.consumption7dKg, 0.001)
        assertEquals(15.0, granjaA.percent, 0.001)
        assertEquals(SiloStatus.ADVERTENCIA, granjaA.status)
        assertEquals(SiloStatus.NORMAL, s.farms.first { it.farm.id == 2L }.status)
    }

    @Test
    fun el_porcentaje_global_es_cero_sin_silos() = runTest {
        every { repo.farms } returns flowOf(emptyList())
        every { repo.silos } returns flowOf(emptyList())
        every { repo.consumptionSince(any()) } returns flowOf(emptyList())
        val vm = SummaryViewModel(repo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect { } }

        assertEquals(0.0, vm.state.value.percent, 0.001)
    }

    // ---------------- AlertsViewModel ----------------

    @Test
    fun las_alertas_se_exponen_y_se_pueden_marcar_como_leidas() = runTest {
        val alerta = Alert(4, 1, "Silo A-2 en nivel crítico", 1L)
        every { repo.alerts } returns flowOf(listOf(alerta))
        coEvery { repo.markAlertRead(4) } returns Unit
        val vm = AlertsViewModel(repo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.alerts.collect { } }

        assertEquals(listOf(alerta), vm.alerts.value)
        vm.markRead(4)
        coVerify { repo.markAlertRead(4) }
        assertTrue(vm.alerts.value.isNotEmpty())
    }
}
