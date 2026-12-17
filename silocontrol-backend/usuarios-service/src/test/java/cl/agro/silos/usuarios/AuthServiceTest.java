package cl.agro.silos.usuarios;

import cl.agro.silos.usuarios.dto.AuthResponse;
import cl.agro.silos.usuarios.dto.LoginRequest;
import cl.agro.silos.usuarios.dto.RegistroRequest;
import cl.agro.silos.usuarios.error.ConflictoException;
import cl.agro.silos.usuarios.error.CredencialesInvalidasException;
import cl.agro.silos.usuarios.model.Rol;
import cl.agro.silos.usuarios.model.Usuario;
import cl.agro.silos.usuarios.repository.UsuarioRepository;
import cl.agro.silos.usuarios.security.JwtService;
import cl.agro.silos.usuarios.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private UsuarioRepository repo;
    private PasswordEncoder encoder;
    private AuthService service;

    @BeforeEach
    void setUp() {
        repo = mock(UsuarioRepository.class);
        encoder = new BCryptPasswordEncoder();
        JwtService jwt = new JwtService("clave-de-pruebas-que-tiene-mas-de-treinta-y-dos-bytes", 60);
        service = new AuthService(repo, encoder, jwt);
        when(repo.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void el_registro_siempre_crea_un_cliente() {
        AuthResponse r = service.registrar(new RegistroRequest("Ana Pérez", "Ana@Silos.cl", "Clave123"));
        assertEquals(Rol.CLIENTE, r.usuario().rol());
        assertEquals("ana@silos.cl", r.usuario().email());
        assertFalse(r.token().isBlank());
    }

    @Test
    void la_clave_se_guarda_cifrada() {
        service.registrar(new RegistroRequest("Ana Pérez", "ana@silos.cl", "Clave123"));
        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(repo).save(captor.capture());
        String guardada = captor.getValue().getPasswordHash();
        assertNotEquals("Clave123", guardada);
        assertTrue(encoder.matches("Clave123", guardada));
    }

    @Test
    void un_correo_repetido_se_rechaza() {
        when(repo.existsByEmail("ana@silos.cl")).thenReturn(true);
        assertThrows(ConflictoException.class,
                () -> service.registrar(new RegistroRequest("Ana Pérez", "ana@silos.cl", "Clave123")));
        verify(repo, never()).save(any(Usuario.class));
    }

    @Test
    void el_login_con_datos_correctos_devuelve_token() {
        Usuario u = new Usuario("ana@silos.cl", "Ana", encoder.encode("Clave123"), Rol.CLIENTE);
        when(repo.findByEmail("ana@silos.cl")).thenReturn(Optional.of(u));
        AuthResponse r = service.login(new LoginRequest("ANA@silos.cl ", "Clave123"));
        assertEquals(Rol.CLIENTE, r.usuario().rol());
    }

    @Test
    void la_clave_incorrecta_falla() {
        Usuario u = new Usuario("ana@silos.cl", "Ana", encoder.encode("Clave123"), Rol.CLIENTE);
        when(repo.findByEmail("ana@silos.cl")).thenReturn(Optional.of(u));
        assertThrows(CredencialesInvalidasException.class,
                () -> service.login(new LoginRequest("ana@silos.cl", "otra")));
    }

    @Test
    void un_usuario_inexistente_falla() {
        when(repo.findByEmail("nadie@silos.cl")).thenReturn(Optional.empty());
        assertThrows(CredencialesInvalidasException.class,
                () -> service.login(new LoginRequest("nadie@silos.cl", "Clave123")));
    }
}
