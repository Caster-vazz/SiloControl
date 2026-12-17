package cl.agro.silos.ui.silos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.agro.silos.data.Farm
import cl.agro.silos.data.SiloRepository
import cl.agro.silos.domain.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewSiloUiState(
    val isEdit: Boolean = false,
    val farms: List<Farm> = emptyList(),
    val farmId: Long? = null,
    val code: String = "",
    val capacity: String = "",
    val initial: String = "",
    val currentKg: Double = 0.0,
    val farmError: String? = null,
    val codeError: String? = null,
    val capacityError: String? = null,
    val initialError: String? = null,
    val formError: String? = null,
    val saving: Boolean = false,
    val saved: Boolean = false
)

/** Formulario de silo: crea uno nuevo (siloId = null) o edita uno existente. */
class NewSiloViewModel(
    private val repository: SiloRepository,
    private val siloId: Long? = null
) : ViewModel() {

    private val _state = MutableStateFlow(NewSiloUiState(isEdit = siloId != null))
    val state: StateFlow<NewSiloUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val farms = repository.farms.first()
            _state.update { it.copy(farms = farms, farmId = farms.firstOrNull()?.id) }
            if (siloId != null) {
                repository.silo(siloId).first()?.let { silo ->
                    _state.update {
                        it.copy(
                            farmId = silo.farmId,
                            code = silo.code,
                            capacity = silo.capacityKg.toInt().toString(),
                            currentKg = silo.currentKg
                        )
                    }
                }
            }
        }
    }

    fun onFarm(id: Long) = _state.update { it.copy(farmId = id, farmError = null) }

    fun onCode(v: String) = _state.update { it.copy(code = v, codeError = Validators.siloCode(v), formError = null) }

    fun onCapacity(v: String) = _state.update {
        it.copy(
            capacity = v,
            capacityError = capacityError(v, it),
            // la capacidad cambia lo que se considera un nivel inicial válido
            initialError = if (it.initial.isEmpty()) null else Validators.initialLevel(it.initial, Validators.parseNumber(v)),
            formError = null
        )
    }

    fun onInitial(v: String) = _state.update {
        it.copy(
            initial = v,
            initialError = Validators.initialLevel(v, Validators.parseNumber(it.capacity)),
            formError = null
        )
    }

    private fun capacityError(value: String, s: NewSiloUiState): String? =
        if (s.isEdit) Validators.capacityAtLeastLevel(value, s.currentKg) else Validators.capacity(value)

    fun save() {
        val s = _state.value
        if (s.saving) return

        val codeError = Validators.siloCode(s.code)
        val capacityError = capacityError(s.capacity, s)
        val capacity = Validators.parseNumber(s.capacity)
        // al editar no hay nivel inicial: el nivel solo cambia con movimientos
        val initialError = if (s.isEdit) null else Validators.initialLevel(s.initial, capacity)
        val farmError = if (s.farmId == null) "Selecciona una granja" else null

        if (listOf(codeError, capacityError, initialError, farmError).any { it != null }) {
            _state.update {
                it.copy(
                    codeError = codeError, capacityError = capacityError,
                    initialError = initialError, farmError = farmError
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(saving = true, formError = null) }
            val result = if (siloId != null) {
                repository.updateSilo(siloId, s.farmId!!, s.code, capacity!!)
            } else {
                repository.createSilo(s.farmId!!, s.code, capacity!!, Validators.parseNumber(s.initial)!!)
            }
            result
                .onSuccess { _state.update { st -> st.copy(saving = false, saved = true) } }
                .onFailure { e -> _state.update { st -> st.copy(saving = false, formError = e.message) } }
        }
    }
}
