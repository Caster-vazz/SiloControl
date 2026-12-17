package cl.agro.silos.domain

import cl.agro.silos.data.Role
import cl.agro.silos.emptyBody
import cl.agro.silos.jsonBody
import cl.agro.silos.network.ApiException
import cl.agro.silos.network.AuthApiService
import cl.agro.silos.network.LoginRequest
import cl.agro.silos.network.LoginResponse
import cl.agro.silos.network.SessionToken
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class AuthServiceTest {

    private val api = mockk<AuthApiService>()
    private val auth = AuthService(api)

    @After
    fun limpiar() {
        SessionToken.jwt = null
    }

    private fun ok(rol: String) =
        Response.success(LoginResponse("token-123", "supervisor@silos.cl", "Supervisor Demo", rol))

    @Test
    fun login_correcto_devuelve_el_usuario_y_guarda_el_token() = runTest {
        coEvery { api.login(LoginRequest("supervisor@silos.cl", "Supervisor1")) } returns ok("SUPERVISOR")

        val result = auth.login("  supervisor@silos.cl ", "Supervisor1")

        assertEquals(Role.SUPERVISOR, result.getOrNull()?.role)
        assertEquals("token-123", SessionToken.jwt)
    }

    @Test
    fun el_rol_del_servidor_no_distingue_mayusculas() = runTest {
        coEvery { api.login(any()) } returns ok("jefatura")
        assertEquals(Role.JEFATURA, auth.login("a@b.cl", "Secreta1").getOrNull()?.role)
    }

    @Test
    fun credenciales_incorrectas_dan_mensaje_claro_y_no_guardan_token() = runTest {
        coEvery { api.login(any()) } returns
                Response.error(401, jsonBody("""{"message":"Correo o contraseña incorrectos"}"""))

        val result = auth.login("a@b.cl", "mala")

        assertEquals("Correo o contraseña incorrectos", result.exceptionOrNull()?.message)
        assertNull(SessionToken.jwt)
    }

    @Test
    fun sin_conexion_informa_el_problema_de_red() = runTest {
        coEvery { api.login(any()) } throws IOException("sin red")

        val error = auth.login("a@b.cl", "Secreta1").exceptionOrNull()

        assertTrue(error is ApiException)
        assertEquals("Sin conexión con el servidor", error?.message)
    }

    @Test
    fun error_del_servidor_no_se_confunde_con_credenciales_malas() = runTest {
        coEvery { api.login(any()) } returns Response.error(500, emptyBody())
        assertEquals("Error del servidor (500)", auth.login("a@b.cl", "Secreta1").exceptionOrNull()?.message)
    }

    @Test
    fun rol_desconocido_es_rechazado() = runTest {
        coEvery { api.login(any()) } returns ok("ADMIN")
        assertTrue(auth.login("a@b.cl", "Secreta1").isFailure)
        assertNull(SessionToken.jwt)
    }

    @Test
    fun logout_borra_el_token() {
        SessionToken.jwt = "abc"
        auth.logout()
        assertNull(SessionToken.jwt)
    }

    @Test
    fun hay_tres_usuarios_de_prueba_uno_por_perfil() {
        assertEquals(setOf(Role.OPERARIO, Role.SUPERVISOR, Role.JEFATURA), auth.demoCredentials.map { it.first.role }.toSet())
    }
}
