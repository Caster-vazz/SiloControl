package cl.agro.silos.ui

import cl.agro.silos.MainDispatcherRule
import cl.agro.silos.data.Farm
import cl.agro.silos.data.Movement
import cl.agro.silos.data.MovementType
import cl.agro.silos.data.SiloRepository
import cl.agro.silos.data.Weather
import cl.agro.silos.data.WeatherRepository
import cl.agro.silos.network.ApiException
import cl.agro.silos.testSilo
import cl.agro.silos.ui.silos.SiloDetailViewModel
import cl.agro.silos.ui.silos.WeatherUi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SiloDetailViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<SiloRepository>()
    private val weatherRepo = mockk<WeatherRepository>()
    private val farm = Farm(1, "Granja Los Aromos", "Maule", -35.4, -71.6)

    private fun movement(id: Long, ts: Long, level: Double) =
        Movement(id, 1, MovementType.CONSUMO, 100.0, level, ts)

    private fun crearViewModel(): SiloDetailViewModel {
        every { repo.silo(1) } returns flowOf(testSilo())
        every { repo.movements(1) } returns flowOf(listOf(movement(2, 200, 800.0), movement(1, 100, 900.0)))
        return SiloDetailViewModel(1, repo, weatherRepo)
    }

    @Test
    fun muestra_el_clima_de_la_granja() = runTest {
        coEvery { repo.farmOfSilo(1) } returns farm
        coEvery { weatherRepo.current(-35.4, -71.6) } returns Result.success(Weather(21.5, 55.0, 0.0, 10.0))
        val vm = crearViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect { } }

        val state = vm.state.value
        assertTrue(state.weather is WeatherUi.Ok)
        assertEquals("Granja Los Aromos", state.farmName)
        assertEquals(1L, state.silo?.id)
    }

    @Test
    fun el_grafico_ordena_los_movimientos_por_fecha() = runTest {
        coEvery { repo.farmOfSilo(1) } returns farm
        coEvery { weatherRepo.current(any(), any()) } returns Result.success(Weather(20.0, null, null, null))
        val vm = crearViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect { } }

        assertEquals(listOf(100L to 900.0, 200L to 800.0), vm.state.value.chartPoints)
    }

    @Test
    fun si_falla_la_api_externa_se_informa_sin_afectar_el_resto() = runTest {
        coEvery { repo.farmOfSilo(1) } returns farm
        coEvery { weatherRepo.current(any(), any()) } returns Result.failure(ApiException(0, "Sin conexión con el servidor"))
        val vm = crearViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect { } }

        val weather = vm.state.value.weather
        assertTrue(weather is WeatherUi.Failed)
        assertEquals("Sin conexión con el servidor", (weather as WeatherUi.Failed).message)
        assertEquals(1L, vm.state.value.silo?.id)
    }

    @Test
    fun una_granja_sin_coordenadas_no_consulta_la_api() = runTest {
        coEvery { repo.farmOfSilo(1) } returns Farm(1, "Sin GPS", "Maule")
        val vm = crearViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect { } }

        assertTrue(vm.state.value.weather is WeatherUi.Failed)
        coVerify(exactly = 0) { weatherRepo.current(any(), any()) }
    }

    @Test
    fun eliminar_correctamente_marca_el_silo_como_eliminado() = runTest {
        coEvery { repo.farmOfSilo(1) } returns farm
        coEvery { weatherRepo.current(any(), any()) } returns Result.success(Weather(20.0, null, null, null))
        coEvery { repo.deleteSilo(1) } returns Result.success(Unit)
        val vm = crearViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect { } }

        vm.delete()
        advanceUntilIdle()

        assertTrue(vm.state.value.deleted)
        assertFalse(vm.state.value.deleting)
    }

    @Test
    fun si_eliminar_falla_muestra_el_error_y_se_puede_descartar() = runTest {
        coEvery { repo.farmOfSilo(1) } returns farm
        coEvery { weatherRepo.current(any(), any()) } returns Result.success(Weather(20.0, null, null, null))
        coEvery { repo.deleteSilo(1) } returns Result.failure(ApiException(403, "No tienes permisos para esta acción"))
        val vm = crearViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect { } }

        vm.delete()
        advanceUntilIdle()
        assertEquals("No tienes permisos para esta acción", vm.state.value.actionError)
        assertFalse(vm.state.value.deleted)

        vm.dismissError()
        assertEquals(null, vm.state.value.actionError)
    }
}
