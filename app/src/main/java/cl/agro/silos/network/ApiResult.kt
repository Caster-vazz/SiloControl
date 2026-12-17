package cl.agro.silos.network

import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import retrofit2.Response
import java.io.IOException

/** Token JWT de la sesión actual (en memoria; SessionStore lo guarda para restaurarlo al reabrir). */
object SessionToken {
    @Volatile
    var jwt: String? = null
}

/** Error de un microservicio: [code] es el HTTP status (0 = sin conexión o respuesta ilegible). */
class ApiException(val code: Int, message: String) : Exception(message)

/** Extrae {"message": "..."} del cuerpo de error que devuelven los microservicios. */
fun parseApiMessage(raw: String?): String? = runCatching {
    JsonParser.parseString(raw).asJsonObject.get("message")?.asString
}.getOrNull()

private fun <T> httpError(response: Response<T>): ApiException {
    val fromServer = parseApiMessage(response.errorBody()?.string())
    val message = fromServer ?: when (response.code()) {
        401 -> "Sesión expirada. Vuelve a iniciar sesión"
        403 -> "No tienes permisos para esta acción"
        404 -> "No encontrado"
        409 -> "Conflicto con los datos existentes"
        else -> "Error del servidor (${response.code()})"
    }
    return ApiException(response.code(), message)
}

private val NO_CONNECTION = ApiException(0, "Sin conexión con el servidor")

/** Ejecuta una llamada Retrofit y traduce cualquier falla a un Result con mensaje para la pantalla. */
suspend fun <T : Any> safeCall(block: suspend () -> Response<T>): Result<T> = try {
    val response = block()
    val body = response.body()
    when {
        response.isSuccessful && body != null -> Result.success(body)
        response.isSuccessful -> Result.failure(ApiException(response.code(), "Respuesta vacía del servidor"))
        else -> Result.failure(httpError(response))
    }
} catch (e: IOException) {
    Result.failure(NO_CONNECTION)
} catch (e: JsonParseException) {
    Result.failure(ApiException(0, "Respuesta inesperada del servidor"))
}

/** Igual que [safeCall] para endpoints sin cuerpo de respuesta (DELETE → 204). */
suspend fun safeCallEmpty(block: suspend () -> Response<Void>): Result<Unit> = try {
    val response = block()
    if (response.isSuccessful) Result.success(Unit) else Result.failure(httpError(response))
} catch (e: IOException) {
    Result.failure(NO_CONNECTION)
}
