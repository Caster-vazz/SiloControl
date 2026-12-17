package cl.agro.silos.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Contratos JSON del microservicio inventario-service. Todas las cantidades van en kg.
data class GranjaDto(val id: Long, val nombre: String, val region: String, val latitud: Double, val longitud: Double)

data class SiloDto(
    val id: Long,
    val granjaId: Long,
    val codigo: String,
    val capacidadKg: Double,
    val nivelKg: Double,
    val actualizadoEn: Long
)

data class SiloRequest(val granjaId: Long, val codigo: String, val capacidadKg: Double, val nivelKg: Double)

data class MovimientoDto(
    val id: Long,
    val siloId: Long,
    val tipo: String,
    val kg: Double,
    val nivelResultanteKg: Double,
    val timestamp: Long
)

data class MovimientoRequest(val siloId: Long, val tipo: String, val kg: Double)

data class CursoDto(
    val id: Long,
    val nombre: String,
    val carrera: String
)

/** Microservicio inventario-service (puerto 8082). Requiere el JWT en cada llamada. */
interface InventarioApiService {

    @GET("api/granjas")
    suspend fun obtenerGranjas(): Response<List<GranjaDto>>

    @GET("api/silos")
    suspend fun obtenerSilos(): Response<List<SiloDto>>

    @GET("api/cursos")
    suspend fun obtenerCursos(): Response<List<CursoDto>>

    @POST("api/silos")
    suspend fun crearSilo(@Body request: SiloRequest): Response<SiloDto>

    @PUT("api/silos/{id}")
    suspend fun actualizarSilo(@Path("id") id: Long, @Body request: SiloRequest): Response<SiloDto>

    @DELETE("api/silos/{id}")
    suspend fun eliminarSilo(@Path("id") id: Long): Response<Void>

    @GET("api/movimientos")
    suspend fun obtenerMovimientos(): Response<List<MovimientoDto>>

    @POST("api/movimientos")
    suspend fun registrarMovimiento(@Body request: MovimientoRequest): Response<MovimientoDto>
}
