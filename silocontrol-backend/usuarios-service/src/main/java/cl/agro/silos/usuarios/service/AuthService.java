package cl.agro.silos.usuarios.service;

import cl.agro.silos.usuarios.dto.AuthResponse;
import cl.agro.silos.usuarios.dto.LoginRequest;
import cl.agro.silos.usuarios.dto.RegistroRequest;
import cl.agro.silos.usuarios.dto.UsuarioResponse;
import cl.agro.silos.usuarios.error.ConflictoException;
import cl.agro.silos.usuarios.error.CredencialesInvalidasException;
import cl.agro.silos.usuarios.model.Rol;
import cl.agro.silos.usuarios.model.Usuario;
import cl.agro.silos.usuarios.repository.UsuarioRepository;
import cl.agro.silos.usuarios.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    /** Toda cuenta creada desde la app es CLIENTE: el rol nunca viene del cliente. */
    @Transactional
    public AuthResponse registrar(RegistroRequest req) {
        String email = normalizar(req.email());
        if (usuarios.existsByEmail(email)) {
            throw new ConflictoException("Ese correo ya está registrado");
        }
        Usuario u = usuarios.save(new Usuario(email, req.nombre().trim(), encoder.encode(req.password()), Rol.CLIENTE));
        return respuesta(u);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        // Mismo error para correo inexistente y clave incorrecta: no revela qué cuentas existen.
        Usuario u = usuarios.findByEmail(normalizar(req.email()))
                .filter(x -> encoder.matches(req.password(), x.getPasswordHash()))
                .orElseThrow(CredencialesInvalidasException::new);
        return respuesta(u);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse perfil(String email) {
        return usuarios.findByEmail(email).map(UsuarioResponse::de)
                .orElseThrow(CredencialesInvalidasException::new);
    }

    private AuthResponse respuesta(Usuario u) {
        return new AuthResponse(jwt.generar(u.getEmail(), u.getRol().name()), UsuarioResponse.de(u));
    }

    private String normalizar(String email) {
        return email.trim().toLowerCase();
    }
}
