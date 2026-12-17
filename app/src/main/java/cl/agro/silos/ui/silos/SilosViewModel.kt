package cl.agro.silos.ui.silos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.agro.silos.data.Farm
import cl.agro.silos.data.Silo
import cl.agro.silos.data.SiloRepository
import cl.agro.silos.data.SiloStatus
import cl.agro.silos.data.status
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FarmGroup(val farm: Farm, val silos: List<Silo>)

data class SilosUiState(
    val groups: List<FarmGroup> = emptyList(),
    val filter: SiloStatus? = null,
    val loading: Boolean = true,
    val syncing: Boolean = false,
    val syncError: String? = null
)

class SilosViewModel(private val repository: SiloRepository) : ViewModel() {

    private data class Sync(val running: Boolean = true, val error: String? = null)

    private val filter = MutableStateFlow<SiloStatus?>(null)
    private val sync = MutableStateFlow(Sync())

    val state: StateFlow<SilosUiState> = combine(
        repository.farms, repository.silos, filter, sync
    ) { farms, silos, selected, status ->
        val groups = farms.map { farm ->
            FarmGroup(
                farm,
                silos.filter { it.farmId == farm.id && (selected == null || it.status() == selected) }
            )
        }.filter { it.silos.isNotEmpty() }
        SilosUiState(
            groups = groups,
            filter = selected,
            loading = farms.isEmpty() && status.running,
            syncing = status.running,
            syncError = status.error
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SilosUiState())

    init {
        refresh()
    }

    fun onFilter(status: SiloStatus?) {
        filter.value = status
    }

    /** Descarga los datos del microservicio. Si falla, la app sigue mostrando la caché local. */
    fun refresh() {
        viewModelScope.launch {
            sync.value = Sync(running = true)
            val result = repository.refresh()
            sync.value = Sync(running = false, error = result.exceptionOrNull()?.message)
        }
    }
}
