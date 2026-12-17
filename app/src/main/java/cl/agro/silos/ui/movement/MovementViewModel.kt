package cl.agro.silos.ui.movement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.agro.silos.data.MovementType
import cl.agro.silos.data.Silo
import cl.agro.silos.data.SiloRepository
import cl.agro.silos.domain.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MovementUiState(
    val silo: Silo? = null,
    val type: MovementType = MovementType.CONSUMO,
    val kgText: String = "",
    val kgError: String? = null,
    val photoUri: String? = null,
    val formError: String? = null,
    val saving: Boolean = false,
    val saved: Boolean = false
)

class MovementViewModel(
    private val siloId: Long,
    private val repository: SiloRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MovementUiState())
    val state: StateFlow<MovementUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.silo(siloId).collect { silo -> _state.update { it.copy(silo = silo) } }
        }
    }

    fun onTypeChange(type: MovementType) = _state.update {
        // al cambiar el tipo se revalida la cantidad ya escrita
        it.copy(type = type, kgError = validate(it.kgText, type, it.silo), formError = null)
    }

    fun onKgChange(text: String) = _state.update {
        it.copy(kgText = text, kgError = validate(text, it.type, it.silo), formError = null)
    }

    fun onPhotoPending(uri: String) = _state.update { it.copy(photoUri = uri) }
    fun clearPhoto() = _state.update { it.copy(photoUri = null) }
    fun onCameraError(message: String) = _state.update { it.copy(formError = message) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val error = validate(s.kgText, s.type, s.silo)
        if (error != null) {
            _state.update { it.copy(kgError = error) }
            return
        }
        val kg = Validators.parseNumber(s.kgText) ?: return

        viewModelScope.launch {
            _state.update { it.copy(saving = true, formError = null) }
            repository.register(siloId, s.type, kg, s.photoUri)
                .onSuccess { _state.update { st -> st.copy(saving = false, saved = true) } }
                .onFailure { e -> _state.update { st -> st.copy(saving = false, formError = e.message) } }
        }
    }

    private fun validate(text: String, type: MovementType, silo: Silo?): String? =
        if (silo == null) null
        else Validators.movementKg(text, type, silo.currentKg, silo.capacityKg)
}
