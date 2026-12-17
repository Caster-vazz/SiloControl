package cl.agro.silos.inventario.dto;

import cl.agro.silos.inventario.model.TipoMovimiento;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MovimientoRequest(
        @NotNull(message = "Indica el tipo de movimiento")
        TipoMovimiento tipo,

        @NotNull(message = "Ingresa la cantidad")
        @Positive(message = "La cantidad debe ser mayor a 0")
        Double kg
) { }
