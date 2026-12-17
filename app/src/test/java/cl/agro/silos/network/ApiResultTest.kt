package cl.agro.silos.network

import cl.agro.silos.emptyBody
import cl.agro.silos.jsonBody
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class ApiResultTest {

    @Test fun extrae_el_mensaje_del_servidor() =
        assertEquals("Ya existe", parseApiMessage("""{"message":"Ya existe"}"""))

    @Test fun cuerpo_sin_mensaje_devuelve_null() = assertNull(parseApiMessage("""{"otro":1}"""))
    @Test fun cuerpo_vacio_devuelve_null() = assertNull(parseApiMessage(""))
    @Test fun cuerpo_nulo_devuelve_null() = assertNull(parseApiMessage(null))

    @Test
    fun respuesta_exitosa_entrega_el_cuerpo() = runTest {
        val result = safeCall { Response.success("hola") }
        assertEquals("hola", result.getOrNull())
    }

    @Test
    fun usa_el_mensaje_que_envia_el_servidor() = runTest {
        val result = safeCall<String> { Response.error(409, jsonBody("""{"message":"Código repetido"}""")) }
        val error = result.exceptionOrNull() as ApiException
        assertEquals(409, error.code)
        assertEquals("Código repetido", error.message)
    }

    @Test
    fun sin_mensaje_usa_uno_por_defecto_segun_el_codigo() = runTest {
        suspend fun mensaje(code: Int) =
            safeCall<String> { Response.error(code, emptyBody()) }.exceptionOrNull()?.message

        assertEquals("Sesión expirada. Vuelve a iniciar sesión", mensaje(401))
        assertEquals("No tienes permisos para esta acción", mensaje(403))
        assertEquals("No encontrado", mensaje(404))
        assertEquals("Conflicto con los datos existentes", mensaje(409))
        assertEquals("Error del servidor (503)", mensaje(503))
    }

    @Test
    fun cuerpo_vacio_en_respuesta_exitosa_es_un_error() = runTest {
        val result = safeCall<String> { Response.success<String>(null) }
        assertTrue(result.isFailure)
    }

    @Test
    fun falla_de_red_se_convierte_en_sin_conexion() = runTest {
        val error = safeCall<String> { throw IOException("timeout") }.exceptionOrNull() as ApiException
        assertEquals(0, error.code)
        assertEquals("Sin conexión con el servidor", error.message)
    }

    @Test
    fun json_invalido_se_informa_como_respuesta_inesperada() = runTest {
        val error = safeCall<String> { throw com.google.gson.JsonParseException("malo") }.exceptionOrNull()
        assertEquals("Respuesta inesperada del servidor", error?.message)
    }

    @Test
    fun delete_exitoso_devuelve_unit() = runTest {
        assertTrue(safeCallEmpty { Response.success<Void>(null) }.isSuccess)
    }

    @Test
    fun delete_con_error_usa_el_mensaje_del_servidor() = runTest {
        val result = safeCallEmpty { Response.error(404, jsonBody("""{"message":"Silo no encontrado"}""")) }
        assertEquals("Silo no encontrado", result.exceptionOrNull()?.message)
    }

    @Test
    fun delete_sin_red_informa_sin_conexion() = runTest {
        val result = safeCallEmpty { throw IOException() }
        assertEquals("Sin conexión con el servidor", result.exceptionOrNull()?.message)
    }
}
