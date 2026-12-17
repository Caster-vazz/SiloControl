package cl.agro.silos.network

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

data class CurrentWeatherDto(
    @SerializedName("temperature_2m") val temperature: Double?,
    @SerializedName("relative_humidity_2m") val humidity: Double?,
    @SerializedName("precipitation") val precipitation: Double?,
    @SerializedName("wind_speed_10m") val windSpeed: Double?
)

data class WeatherResponse(val current: CurrentWeatherDto?)

/** API externa Open-Meteo (gratuita, sin clave): clima actual según las coordenadas de la granja. */
interface WeatherApiService {
    @GET("v1/forecast")
    suspend fun current(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m"
    ): Response<WeatherResponse>
}
