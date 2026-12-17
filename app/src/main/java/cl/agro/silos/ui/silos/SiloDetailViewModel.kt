package cl.agro.silos.ui.silos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.agro.silos.data.Movement
import cl.agro.silos.data.Silo
import cl.agro.silos.data.SiloRepository
import cl.agro.silos.data.Weather
import cl.agro.silos.data.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado del clima de la granja (API externa). */
sealed interface WeatherUi {
    data object Loading : WeatherUi
    data class Ok(val weather: Weather) : WeatherUi
    data class Failed(val message: String) : WeatherUi
}

data class SiloDetailUiState(
    val silo: Silo? = null,
    val movements: List<Movement> = emptyList(),
    val loading: Boolean = true,
    val weather: WeatherUi = WeatherUi.Loading,
    val farmName: String? = null,
    val deleting: Boolean = false,
    val deleted: Boolean = false,
    val actionError: String? = null
) {
    /** Puntos (tiempo, kg) en orden cronológico para el gráfico de historial. */
    val chartPoints: List<Pair<Long, Double>>
        get() = movements.sortedBy { it.timestamp }.map { it.timestamp to it.resultingKg }
}

class SiloDetailViewModel(
    private val siloId: Long,
    private val repository: SiloRepository,
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private data class Extra(
        val weather: WeatherUi = WeatherUi.Loading,
        val farmName: String? = null,
        val deleting: Boolean = false,
        val deleted: Boolean = false,
        val error: String? = null
    )

    private val extra = MutableStateFlow(Extra())

    val state: StateFlow<SiloDetailUiState> = combine(
        repository.silo(siloId), repository.movements(siloId), extra
    ) { silo, movements, e ->
        SiloDetailUiState(
            silo = silo, movements = movements, loading = false,
            weather = e.weather, farmName = e.farmName,
            deleting = e.deleting, deleted = e.deleted, actionError = e.error
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SiloDetailUiState())

    init {
        loadWeather()
    }

    /** Consulta el clima actual en las coordenadas de la granja del silo. */
    fun loadWeather() {
        viewModelScope.launch {
            extra.update { it.copy(weather = WeatherUi.Loading) }
            val farm = repository.farmOfSilo(siloId)
            if (farm == null || (farm.latitude == 0.0 && farm.longitude == 0.0)) {
                extra.update { it.copy(weather = WeatherUi.Failed("La granja no tiene ubicación")) }
                return@launch
            }
            weatherRepository.current(farm.latitude, farm.longitude)
                .onSuccess { w -> extra.update { it.copy(weather = WeatherUi.Ok(w), farmName = farm.name) } }
                .onFailure { e ->
                    extra.update {
                        it.copy(weather = WeatherUi.Failed(e.message ?: "No se pudo obtener el clima"), farmName = farm.name)
                    }
                }
        }
    }

    fun delete() {
        viewModelScope.launch {
            extra.update { it.copy(deleting = true, error = null) }
            repository.deleteSilo(siloId)
                .onSuccess { extra.update { st -> st.copy(deleting = false, deleted = true) } }
                .onFailure { e -> extra.update { st -> st.copy(deleting = false, error = e.message) } }
        }
    }

    fun dismissError() = extra.update { it.copy(error = null) }
}
