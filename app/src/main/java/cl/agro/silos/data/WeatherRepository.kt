package cl.agro.silos.data

import cl.agro.silos.network.WeatherApiService
import cl.agro.silos.network.safeCall

data class Weather(
    val temperatureC: Double,
    val humidityPercent: Double?,
    val precipitationMm: Double?,
    val windKmh: Double?
)

/** Consume la API externa de clima. No toca Room ni los microservicios propios. */
class WeatherRepository(private val api: WeatherApiService) {

    suspend fun current(latitude: Double, longitude: Double): Result<Weather> {
        val body = safeCall { api.current(latitude, longitude) }.getOrElse { return Result.failure(it) }
        val current = body.current ?: return Result.failure(IllegalStateException("Sin datos de clima"))
        val temperature = current.temperature ?: return Result.failure(IllegalStateException("Sin datos de clima"))
        return Result.success(Weather(temperature, current.humidity, current.precipitation, current.windSpeed))
    }
}
