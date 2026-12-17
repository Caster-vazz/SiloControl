package cl.agro.silos.data

import cl.agro.silos.network.CurrentWeatherDto
import cl.agro.silos.network.WeatherApiService
import cl.agro.silos.network.WeatherResponse
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class WeatherRepositoryTest {

    private val api = mockk<WeatherApiService>()
    private val repo = WeatherRepository(api)

    @Test
    fun convierte_la_respuesta_de_la_api_externa() = runTest {
        coEvery { api.current(-35.4, -71.6) } returns
                Response.success(WeatherResponse(CurrentWeatherDto(21.5, 55.0, 0.2, 12.0)))

        val weather = repo.current(-35.4, -71.6).getOrNull()

        assertEquals(21.5, weather?.temperatureC ?: 0.0, 0.001)
        assertEquals(55.0, weather?.humidityPercent ?: 0.0, 0.001)
        assertEquals(12.0, weather?.windKmh ?: 0.0, 0.001)
    }

    @Test
    fun acepta_campos_opcionales_ausentes() = runTest {
        coEvery { api.current(any(), any()) } returns
                Response.success(WeatherResponse(CurrentWeatherDto(18.0, null, null, null)))

        val weather = repo.current(0.0, 0.0).getOrNull()

        assertEquals(18.0, weather?.temperatureC ?: 0.0, 0.001)
        assertNull(weather?.humidityPercent)
    }

    @Test
    fun sin_datos_actuales_es_un_error() = runTest {
        coEvery { api.current(any(), any()) } returns Response.success(WeatherResponse(null))
        assertTrue(repo.current(1.0, 1.0).isFailure)
    }

    @Test
    fun sin_temperatura_es_un_error() = runTest {
        coEvery { api.current(any(), any()) } returns
                Response.success(WeatherResponse(CurrentWeatherDto(null, 50.0, 0.0, 5.0)))
        assertTrue(repo.current(1.0, 1.0).isFailure)
    }

    @Test
    fun sin_internet_informa_sin_conexion() = runTest {
        coEvery { api.current(any(), any()) } throws IOException()
        assertEquals("Sin conexión con el servidor", repo.current(1.0, 1.0).exceptionOrNull()?.message)
    }
}
