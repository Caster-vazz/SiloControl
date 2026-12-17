package cl.agro.silos.inventario.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** ownerEmail solo lo respeta el SUPERVISOR; para un CLIENTE el dueño siempre es quien tiene el token. */
public record GranjaRequest(
        @NotBlank(message = "Ingresa el nombre de la granja")
        @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
        String nombre,

        @NotBlank(message = "Ingresa la región")
        @Size(max = 40, message = "La región admite hasta 40 caracteres")
        String region,

        @Email(message = "Correo del dueño no válido")
        String ownerEmail
) { }
