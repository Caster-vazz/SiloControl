package cl.agro.silos.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(val email: String, val password: String)

data class LoginResponse(val token: String, val email: String, val nombre: String, val rol: String)

/** Microservicio usuarios-service (puerto 8081). */
interface AuthApiService {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
}
