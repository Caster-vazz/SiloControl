package cl.agro.silos.inventario.dto;

import cl.agro.silos.inventario.model.Granja;

public record GranjaResponse(Long id, String nombre, String region, String ownerEmail) {
    public static GranjaResponse de(Granja g) {
        return new GranjaResponse(g.getId(), g.getNombre(), g.getRegion(), g.getOwnerEmail());
    }
}
