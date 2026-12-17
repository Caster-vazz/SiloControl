package cl.agro.silos.ui.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.agro.silos.data.Alert
import cl.agro.silos.data.SiloRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlertsViewModel(private val repository: SiloRepository) : ViewModel() {

    val alerts: StateFlow<List<Alert>> = repository.alerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun markRead(id: Long) {
        viewModelScope.launch { repository.markAlertRead(id) }
    }
}
