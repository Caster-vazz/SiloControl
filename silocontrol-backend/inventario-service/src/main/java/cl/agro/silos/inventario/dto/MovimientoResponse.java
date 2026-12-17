package cl.agro.silos.inventario.dto;

import cl.agro.silos.inventario.model.Movimiento;
import cl.agro.silos.inventario.model.TipoMovimiento;

import java.time.Instant;

public record MovimientoResponse(
        Long id, Long siloId, TipoMovimiento tipo, double kg, double nivelResultanteKg, Instant fecha
) {
    public static MovimientoResponse de(Movimiento m) {
        return new MovimientoResponse(
                m.getId(), m.getSilo().getId(), m.getTipo(), m.getKg(), m.getNivelResultanteKg(), m.getFecha());
    }
}
