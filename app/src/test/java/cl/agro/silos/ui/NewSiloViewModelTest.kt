package cl.agro.silos.ui

import cl.agro.silos.MainDispatcherRule
import cl.agro.silos.data.Farm
import cl.agro.silos.data.SiloRepository
import cl.agro.silos.network.ApiException
import cl.agro.silos.testSilo
import cl.agro.silos.ui.silos.NewSiloViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NewSiloViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val farm = Farm(1, "Granja Los Aromos", "Maule")
    private val repo = mockk<SiloRepository>().also { every { it.farms } returns flowOf(listOf(farm)) }

    // ---------- crear ----------

    @Test
    fun selecciona_la_primera_granja_por_defecto() {
        val vm = NewSiloViewModel(repo)
        assertEquals(1L, vm.state.value.farmId)
        assertFalse(vm.state.value.isEdit)
    }

    @Test
    fun guardar_vacio_marca_todos_los_campos() = runTest {
        val vm = NewSiloViewModel(repo)
        vm.save()
        advanceUntilIdle()

        with(vm.state.value) {
            assertNotNull(codeError)
            assertNotNull(capacityError)
            assertNotNull(initialError)
        }
        coVerify(exactly = 0) { repo.createSilo(any(), any(), any(), any()) }
    }

    @Test
    fun el_nivel_inicial_no_puede_superar_la_capacidad() {
        val vm = NewSiloViewModel(repo)
        vm.onCapacity("10000")
        vm.onInitial("12000")
        assertNotNull(vm.state.value.initialError)
        vm.onCapacity("20000")                       // al subir la capacidad el nivel pasa a ser válido
        assertNull(vm.state.value.initialError)
    }

    @Test
    fun crea_el_silo_con_los_datos_validos() = runTest {
        coEvery { repo.createSilo(1, "S1-4", 20_000.0, 5_000.0) } returns Result.success(testSilo(id = 10, code = "S1-4"))
        val vm = NewSiloViewModel(repo)
        vm.onCode("S1-4")
        vm.onCapacity("20000")
        vm.onInitial("5000")

        vm.save()
        advanceUntilIdle()

        assertTrue(vm.state.value.saved)
    }

    @Test
    fun codigo_repetido_muestra_el_mensaje_del_servidor() = runTest {
        coEvery { repo.createSilo(any(), any(), any(), any()) } returns
                Result.failure(ApiException(409, "Ya existe un silo con el código S1-1"))
        val vm = NewSiloViewModel(repo)
        vm.onCode("S1-1")
        vm.onCapacity("20000")
        vm.onInitial("0")

        vm.save()
        advanceUntilIdle()

        assertEquals("Ya existe un silo con el código S1-1", vm.state.value.formError)
        assertFalse(vm.state.value.saved)
    }

    // ---------- editar ----------

    @Test
    fun al_editar_precarga_los_datos_del_silo() {
        every { repo.silo(5) } returns flowOf(testSilo(id = 5, code = "S1-1", capacity = 20_000.0, current = 8_000.0))
        val vm = NewSiloViewModel(repo, 5)

        with(vm.state.value) {
            assertTrue(isEdit)
            assertEquals("S1-1", code)
            assertEquals("20000", capacity)
            assertEquals(8_000.0, currentKg, 0.001)
        }
    }

    @Test
    fun al_editar_la_capacidad_no_puede_quedar_bajo_el_nivel_actual() {
        every { repo.silo(5) } returns flowOf(testSilo(id = 5, current = 8_000.0))
        val vm = NewSiloViewModel(repo, 5)

        vm.onCapacity("5000")

        assertTrue(vm.state.value.capacityError!!.contains("8000"))
    }

    @Test
    fun editar_guarda_con_updateSilo_y_no_pide_nivel_inicial() = runTest {
        every { repo.silo(5) } returns flowOf(testSilo(id = 5, current = 8_000.0))
        coEvery { repo.updateSilo(5, 1, "S1-1", 25_000.0) } returns Result.success(testSilo(id = 5))
        val vm = NewSiloViewModel(repo, 5)
        vm.onCapacity("25000")

        vm.save()
        advanceUntilIdle()

        assertTrue(vm.state.value.saved)
        assertNull(vm.state.value.initialError)
        coVerify(exactly = 0) { repo.createSilo(any(), any(), any(), any()) }
    }
}
