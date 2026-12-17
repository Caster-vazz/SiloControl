package cl.agro.silos.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos para crear una cuenta. No incluye el rol: toda cuenta nueva es CLIENTE. */
public record RegistroRequest(
        @NotBlank(message = "Ingresa tu nombre")
        @Size(min = 3, max = 40, message = "El nombre debe tener entre 3 y 40 caracteres")
        String nombre,

        @NotBlank(message = "Ingresa tu correo")
        @Email(message = "Correo no válido")
        @Size(max = 120, message = "Correo demasiado largo")
        String email,

        @NotBlank(message = "Ingresa tu contraseña")
        @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres")
        String password
) { }
