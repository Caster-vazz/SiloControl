package cl.agro.silos.ui

import cl.agro.silos.MainDispatcherRule
import cl.agro.silos.data.MovementType
import cl.agro.silos.data.SiloRepository
import cl.agro.silos.network.ApiException
import cl.agro.silos.testSilo
import cl.agro.silos.ui.movement.MovementViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MovementViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val silo = testSilo(current = 5_000.0, capacity = 20_000.0)
    private val repo = mockk<SiloRepository>().also { every { it.silo(1) } returns flowOf(silo) }
    private lateinit var vm: MovementViewModel

    @Before
    fun crearViewModel() {
        vm = MovementViewModel(1, repo)
    }

    @Test
    fun carga_el_silo_al_iniciar() = assertEquals(silo, vm.state.value.silo)

    @Test
    fun guardar_sin_cantidad_muestra_error_y_no_llama_al_repositorio() = runTest {
        vm.save()
        advanceUntilIdle()

        assertNotNull(vm.state.value.kgError)
        coVerify(exactly = 0) { repo.register(any(), any(), any(), any()) }
    }

    @Test
    fun una_carga_que_supera_la_capacidad_indica_el_maximo() {
        vm.onTypeChange(MovementType.CARGA)
        vm.onKgChange("16000")
        assertTrue(vm.state.value.kgError!!.contains("15000"))
    }

    @Test
    fun cambiar_el_tipo_revalida_la_cantidad_escrita() {
        vm.onKgChange("6000")                       // consumo de 6000 con solo 5000 disponibles
        assertNotNull(vm.state.value.kgError)
        vm.onTypeChange(MovementType.CARGA)         // como carga sí cabe
        assertNull(vm.state.value.kgError)
    }

    @Test
    fun guardar_correctamente_marca_el_movimiento_como_guardado() = runTest {
        coEvery { repo.register(1, MovementType.CONSUMO, 100.0, null) } returns Result.success(silo)
        vm.onKgChange("100")

        vm.save()
        advanceUntilIdle()

        assertTrue(vm.state.value.saved)
        assertFalse(vm.state.value.saving)
    }

    @Test
    fun acepta_coma_decimal() = runTest {
        coEvery { repo.register(1, MovementType.CONSUMO, 10.5, null) } returns Result.success(silo)
        vm.onKgChange("10,5")

        vm.save()
        advanceUntilIdle()

        assertTrue(vm.state.value.saved)
    }

    @Test
    fun envia_la_foto_de_evidencia() = runTest {
        coEvery { repo.register(1, MovementType.DESCARGA, 50.0, "content://foto") } returns Result.success(silo)
        vm.onTypeChange(MovementType.DESCARGA)
        vm.onKgChange("50")
        vm.onPhotoPending("content://foto")

        vm.save()
        advanceUntilIdle()

        assertTrue(vm.state.value.saved)
    }

    @Test
    fun quitar_la_foto_la_borra_del_estado() {
        vm.onPhotoPending("content://foto")
        assertEquals("content://foto", vm.state.value.photoUri)
        vm.clearPhoto()
        assertNull(vm.state.value.photoUri)
    }

    @Test
    fun un_error_del_servidor_se_muestra_y_no_marca_guardado() = runTest {
        coEvery { repo.register(any(), any(), any(), any()) } returns
                Result.failure(ApiException(0, "Sin conexión con el servidor"))
        vm.onKgChange("100")

        vm.save()
        advanceUntilIdle()

        assertEquals("Sin conexión con el servidor", vm.state.value.formError)
        assertFalse(vm.state.value.saved)
        assertFalse(vm.state.value.saving)
    }

    @Test
    fun si_la_camara_falla_se_informa_en_el_formulario() {
        vm.onCameraError("Este dispositivo no tiene una app de cámara disponible")
        assertEquals("Este dispositivo no tiene una app de cámara disponible", vm.state.value.formError)
    }
}
