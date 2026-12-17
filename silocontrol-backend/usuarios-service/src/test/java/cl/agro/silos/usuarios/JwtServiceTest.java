package cl.agro.silos.usuarios;

import cl.agro.silos.usuarios.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String SECRETO = "clave-de-pruebas-que-tiene-mas-de-treinta-y-dos-bytes";

    @Test
    void el_token_guarda_el_correo_y_el_rol() {
        JwtService jwt = new JwtService(SECRETO, 60);
        Claims claims = jwt.leer(jwt.generar("ana@silos.cl", "CLIENTE"));
        assertEquals("ana@silos.cl", claims.getSubject());
        assertEquals("CLIENTE", claims.get("rol", String.class));
    }

    @Test
    void un_token_vencido_se_rechaza() {
        JwtService jwt = new JwtService(SECRETO, -1);
        String token = jwt.generar("ana@silos.cl", "CLIENTE");
        assertThrows(JwtException.class, () -> jwt.leer(token));
    }

    @Test
    void un_token_alterado_se_rechaza() {
        JwtService jwt = new JwtService(SECRETO, 60);
        String token = jwt.generar("ana@silos.cl", "CLIENTE");
        String alterado = token.substring(0, token.length() - 2) + "xx";
        assertThrows(JwtException.class, () -> jwt.leer(alterado));
    }

    @Test
    void un_token_firmado_con_otra_clave_se_rechaza() {
        String token = new JwtService(SECRETO, 60).generar("ana@silos.cl", "CLIENTE");
        JwtService otro = new JwtService("otra-clave-distinta-que-tambien-supera-los-treinta-y-dos-bytes", 60);
        assertThrows(JwtException.class, () -> otro.leer(token));
    }
}
