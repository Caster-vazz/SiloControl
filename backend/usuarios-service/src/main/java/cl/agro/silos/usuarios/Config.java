package cl.agro.silos.usuarios;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@Configuration
public class Config {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Usuarios ficticios (los mismos que muestra la pantalla de login de la app). */
    @Bean
    public CommandLineRunner datosIniciales(UsuarioRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.count() > 0) return;
            repo.save(new Usuario("operario@silos.cl", encoder.encode("Operario1"), "Operario Demo", "OPERARIO"));
            repo.save(new Usuario("supervisor@silos.cl", encoder.encode("Supervisor1"), "Supervisor Demo", "SUPERVISOR"));
            repo.save(new Usuario("jefatura@silos.cl", encoder.encode("Jefatura1"), "Jefatura Demo", "JEFATURA"));
        };
    }

    @RestControllerAdvice
    public static class Errores {
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, String>> validacion(MethodArgumentNotValidException e) {
            String mensaje = e.getBindingResult().getFieldErrors().stream()
                    .map(f -> f.getDefaultMessage()).findFirst().orElse("Solicitud inválida");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", mensaje));
        }
    }
}
