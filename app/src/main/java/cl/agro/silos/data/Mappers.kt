package cl.agro.silos.data

import cl.agro.silos.network.GranjaDto
import cl.agro.silos.network.MovimientoDto
import cl.agro.silos.network.SiloDto

// DTO del microservicio -> entidad de Room
fun GranjaDto.toEntity() = Farm(id, nombre, region, latitud, longitud)

fun SiloDto.toEntity() = Silo(id, granjaId, codigo, capacidadKg, nivelKg, actualizadoEn)

fun MovimientoDto.toEntity() = Movement(
    id = id,
    siloId = siloId,
    type = MovementType.entries.firstOrNull { it.name == tipo } ?: MovementType.CONSUMO,
    kg = kg,
    resultingKg = nivelResultanteKg,
    timestamp = timestamp
)
