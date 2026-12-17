package cl.agro.silos.inventario.dto;

import cl.agro.silos.inventario.model.Alerta;

import java.time.Instant;

public record AlertaResponse(Long id, Long siloId, String siloCodigo, String mensaje, Instant fecha, boolean leida) {
    public static AlertaResponse de(Alerta a) {
        return new AlertaResponse(
                a.getId(), a.getSilo().getId(), a.getSilo().getCodigo(), a.getMensaje(), a.getFecha(), a.isLeida());
    }
}
