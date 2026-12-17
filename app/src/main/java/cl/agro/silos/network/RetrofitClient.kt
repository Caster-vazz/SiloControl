package cl.agro.silos.network

import cl.agro.silos.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Construye los clientes Retrofit.
 * - Microservicios propios: HTTP al host de BuildConfig.API_HOST, con el JWT en cada llamada.
 * - API externa (Open-Meteo): HTTPS y un cliente SEPARADO sin el JWT, para no filtrar el token a terceros.
 */
object RetrofitClient {

    private val host = BuildConfig.API_HOST

    private val authInterceptor = Interceptor { chain ->
        val builder = chain.request().newBuilder()
        SessionToken.jwt?.let { builder.header("Authorization", "Bearer $it") }
        chain.proceed(builder.build())
    }

    // Nivel BASIC (solo URL y código): BODY dejaría contraseñas y tokens en Logcat.
    private fun logging() = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
        redactHeader("Authorization")
    }

    private val privateClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging())
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val publicClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(logging())
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private fun <T> create(baseUrl: String, client: OkHttpClient, service: Class<T>): T =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(service)

    val authApi: AuthApiService by lazy {
        create("http://$host:8081/", privateClient, AuthApiService::class.java)
    }

    val inventarioApi: InventarioApiService by lazy {
        create("http://$host:8082/", privateClient, InventarioApiService::class.java)
    }

    val weatherApi: WeatherApiService by lazy {
        create("https://api.open-meteo.com/", publicClient, WeatherApiService::class.java)
    }
}
