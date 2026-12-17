package cl.agro.silos.usuarios;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public final class Dtos {
    private Dtos() { }

    public record LoginRequest(@NotBlank(message = "El correo es obligatorio") @Email(message = "Correo no válido") String email,
                               @NotBlank(message = "La contraseña es obligatoria") String password) { }

    public record LoginResponse(String token, String email, String nombre, String rol) { }
}
