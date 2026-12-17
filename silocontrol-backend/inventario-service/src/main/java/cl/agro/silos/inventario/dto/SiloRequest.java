package cl.agro.silos.inventario.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;

public record SiloRequest(
        @NotNull(message = "Indica la granja")
        Long granjaId,

        @NotBlank(message = "Ingresa el código del silo")
        @Pattern(regexp = "^[A-Za-z0-9-]{2,10}$", message = "Código de 2 a 10 letras, números o guiones")
        String codigo,

        @NotNull(message = "Ingresa la capacidad")
        @DecimalMin(value = "1000.0", message = "La capacidad mínima es 1.000 kg")
        @DecimalMax(value = "100000.0", message = "La capacidad máxima es 100.000 kg")
        Double capacidadKg,

        @NotNull(message = "Ingresa el nivel inicial")
        @PositiveOrZero(message = "El nivel no puede ser negativo")
        Double nivelInicialKg
) { }
