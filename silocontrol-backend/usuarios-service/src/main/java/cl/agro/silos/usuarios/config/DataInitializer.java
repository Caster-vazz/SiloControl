package cl.agro.silos.usuarios.config;

import cl.agro.silos.usuarios.model.Rol;
import cl.agro.silos.usuarios.model.Usuario;
import cl.agro.silos.usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Carga las cuentas de prueba la primera vez (los perfiles internos no se crean desde la app). */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public DataInitializer(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (usuarios.count() > 0) return;
        crear("operario@silos.cl", "Operario Demo", "Operario1", Rol.OPERARIO);
        crear("supervisor@silos.cl", "Supervisor Demo", "Supervisor1", Rol.SUPERVISOR);
        crear("jefatura@silos.cl", "Jefatura Demo", "Jefatura1", Rol.JEFATURA);
        crear("cliente@silos.cl", "Cliente Demo", "Cliente1", Rol.CLIENTE);
        crear("cliente2@silos.cl", "Cliente Dos", "Cliente2", Rol.CLIENTE);
    }

    private void crear(String email, String nombre, String clave, Rol rol) {
        usuarios.save(new Usuario(email, nombre, encoder.encode(clave), rol));
    }
}
