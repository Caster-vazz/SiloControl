package cl.agro.silos.inventario.dto;

import cl.agro.silos.inventario.model.EstadoSilo;
import cl.agro.silos.inventario.model.Silo;

import java.time.Instant;

public record SiloResponse(
        Long id, Long granjaId, String granjaNombre, String codigo,
        double capacidadKg, double nivelKg, double porcentaje, EstadoSilo estado, Instant actualizadoEn
) {
    public static SiloResponse de(Silo s) {
        return new SiloResponse(
                s.getId(), s.getGranja().getId(), s.getGranja().getNombre(), s.getCodigo(),
                s.getCapacidadKg(), s.getNivelKg(), s.porcentaje(), s.estado(), s.getActualizadoEn());
    }
}
