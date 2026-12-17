package cl.agro.silos.usuarios.controller;

import cl.agro.silos.usuarios.dto.UsuarioResponse;
import cl.agro.silos.usuarios.service.AuthService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final AuthService auth;

    public UsuarioController(AuthService auth) {
        this.auth = auth;
    }

    /** Devuelve el perfil de quien hizo la petición (se identifica por el token, no por parámetros). */
    @GetMapping("/me")
    public UsuarioResponse me(Authentication authentication) {
        return auth.perfil(authentication.getName());
    }
}
