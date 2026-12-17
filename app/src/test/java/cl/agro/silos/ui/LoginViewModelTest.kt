package cl.agro.silos.ui

import cl.agro.silos.MainDispatcherRule
import cl.agro.silos.data.Role
import cl.agro.silos.data.SessionStore
import cl.agro.silos.domain.AuthService
import cl.agro.silos.domain.User
import cl.agro.silos.ui.login.LoginViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val auth = mockk<AuthService>()
    private val session = mockk<SessionStore>(relaxed = true)
    private lateinit var vm: LoginViewModel
    @Before
    fun crearViewModel() {
        vm = LoginViewModel(auth, session)
    }

    private val supervisor = User("supervisor@silos.cl", "Supervisor Demo", Role.SUPERVISOR)

    @Test
    fun escribir_un_correo_invalido_muestra_el_error_al_instante() {
        vm.onEmailChange("abc")
        assertNotNull(vm.state.value.emailError)
        vm.onEmailChange("abc@silos.cl")
        assertNull(vm.state.value.emailError)
    }

    @Test
    fun clave_corta_muestra_error() {
        vm.onPasswordChange("123")
        assertNotNull(vm.state.value.passwordError)
    }

    @Test
    fun enviar_vacio_marca_ambos_campos_y_no_llama_al_servidor() = runTest {
        vm.submit()
        advanceUntilIdle()

        assertNotNull(vm.state.value.emailError)
        assertNotNull(vm.state.value.passwordError)
        coVerify(exactly = 0) { auth.login(any(), any()) }
    }

    @Test
    fun login_correcto_guarda_la_sesion_y_entrega_el_usuario() = runTest {
        coEvery { auth.login("supervisor@silos.cl", "Supervisor1") } returns Result.success(supervisor)
        vm.onEmailChange("supervisor@silos.cl")
        vm.onPasswordChange("Supervisor1")

        vm.submit()
        advanceUntilIdle()

        assertEquals(supervisor, vm.state.value.user)
        assertFalse(vm.state.value.loading)
        verify { session.save(eq(supervisor), any()) }
    }

    @Test
    fun el_perfil_elegido_en_pantalla_reemplaza_al_del_servidor() = runTest {
        coEvery { auth.login(any(), any()) } returns Result.success(supervisor)
        vm.onEmailChange("supervisor@silos.cl")
        vm.onPasswordChange("Supervisor1")
        vm.onRoleSelected(Role.JEFATURA)

        vm.submit()
        advanceUntilIdle()

        assertEquals(Role.JEFATURA, vm.state.value.user?.role)
    }

    @Test
    fun credenciales_incorrectas_muestran_el_mensaje_y_no_inician_sesion() = runTest {
        coEvery { auth.login(any(), any()) } returns Result.failure(IllegalArgumentException("Correo o contraseña incorrectos"))
        vm.onEmailChange("a@b.cl")
        vm.onPasswordChange("Secreta1")

        vm.submit()
        advanceUntilIdle()

        assertEquals("Correo o contraseña incorrectos", vm.state.value.authError)
        assertNull(vm.state.value.user)
        assertFalse(vm.state.value.loading)
        verify(exactly = 0) { session.save(any(), any()) }
    }

    @Test
    fun editar_un_campo_borra_el_error_de_autenticacion() = runTest {
        coEvery { auth.login(any(), any()) } returns Result.failure(IllegalArgumentException("mal"))
        vm.onEmailChange("a@b.cl")
        vm.onPasswordChange("Secreta1")
        vm.submit()
        advanceUntilIdle()
        assertTrue(vm.state.value.authError != null)

        vm.onPasswordChange("Secreta2")
        assertNull(vm.state.value.authError)
    }
}
