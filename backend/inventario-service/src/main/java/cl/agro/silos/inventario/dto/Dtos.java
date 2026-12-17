package cl.agro.silos.inventario.dto;

import cl.agro.silos.inventario.model.TipoMovimiento;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

/** Contratos JSON entre la app móvil y el microservicio. Todas las cantidades van en kg. */
public final class Dtos {
    private Dtos() { }

    public record GranjaDto(Long id, String nombre, String region, double latitud, double longitud) { }

    public record SiloDto(Long id, Long granjaId, String codigo, double capacidadKg, double nivelKg, long actualizadoEn) { }

    public record SiloRequest(
            @NotNull(message = "Selecciona una granja") Long granjaId,
            @NotBlank(message = "El código es obligatorio")
            @Pattern(regexp = "^[A-Za-z0-9-]{2,10}$", message = "Código inválido: usa 2 a 10 letras, números o guiones") String codigo,
            @NotNull(message = "La capacidad es obligatoria")
            @DecimalMin(value = "1000.0", message = "La capacidad mínima es 1000 kg")
            @DecimalMax(value = "100000.0", message = "La capacidad máxima es 100000 kg") Double capacidadKg,
            @NotNull(message = "El nivel es obligatorio")
            @DecimalMin(value = "0.0", message = "El nivel no puede ser negativo") Double nivelKg) { }

    public record MovimientoRequest(
            @NotNull(message = "Falta el silo") Long siloId,
            @NotNull(message = "Falta el tipo de movimiento") TipoMovimiento tipo,
            @NotNull(message = "Falta la cantidad") @Positive(message = "La cantidad debe ser mayor a 0") Double kg) { }

    public record MovimientoDto(Long id, Long siloId, String tipo, double kg, double nivelResultanteKg, long timestamp) { }
}
