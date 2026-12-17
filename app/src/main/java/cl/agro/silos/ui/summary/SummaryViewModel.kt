package cl.agro.silos.ui.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.agro.silos.data.Farm
import cl.agro.silos.data.SiloRepository
import cl.agro.silos.data.SiloStatus
import cl.agro.silos.data.SiloThresholds
import cl.agro.silos.data.status
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class FarmSummary(
    val farm: Farm,
    val siloCount: Int,
    val currentKg: Double,
    val capacityKg: Double,
    val critical: Int,
    val consumption7dKg: Double
) {
    val percent: Double get() = if (capacityKg > 0) currentKg / capacityKg * 100 else 0.0
    val status: SiloStatus get() = SiloThresholds.statusFor(percent)
}

data class SummaryUiState(
    val currentKg: Double = 0.0,
    val capacityKg: Double = 0.0,
    val normal: Int = 0,
    val warning: Int = 0,
    val critical: Int = 0,
    val consumption7dKg: Double = 0.0,
    val farms: List<FarmSummary> = emptyList()
) {
    val percent: Double get() = if (capacityKg > 0) currentKg / capacityKg * 100 else 0.0
    val status: SiloStatus get() = SiloThresholds.statusFor(percent)
}

class SummaryViewModel(repository: SiloRepository) : ViewModel() {

    private val since = System.currentTimeMillis() - 7 * 24 * 3_600_000L

    val state: StateFlow<SummaryUiState> = combine(
        repository.farms, repository.silos, repository.consumptionSince(since)
    ) { farms, silos, consumption ->
        val farmOfSilo = silos.associate { it.id to it.farmId }
        val consumptionByFarm = consumption
            .groupBy { farmOfSilo[it.siloId] }
            .mapValues { (_, list) -> list.sumOf { it.kg } }

        SummaryUiState(
            currentKg = silos.sumOf { it.currentKg },
            capacityKg = silos.sumOf { it.capacityKg },
            normal = silos.count { it.status() == SiloStatus.NORMAL },
            warning = silos.count { it.status() == SiloStatus.ADVERTENCIA },
            critical = silos.count { it.status() == SiloStatus.CRITICO },
            consumption7dKg = consumption.sumOf { it.kg },
            farms = farms.map { farm ->
                val own = silos.filter { it.farmId == farm.id }
                FarmSummary(
                    farm = farm,
                    siloCount = own.size,
                    currentKg = own.sumOf { it.currentKg },
                    capacityKg = own.sumOf { it.capacityKg },
                    critical = own.count { it.status() == SiloStatus.CRITICO },
                    consumption7dKg = consumptionByFarm[farm.id] ?: 0.0
                )
            }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SummaryUiState())
}
