package cl.agro.silos.inventario.service;

import cl.agro.silos.inventario.error.AccesoDenegadoException;
import cl.agro.silos.inventario.error.NoEncontradoException;
import cl.agro.silos.inventario.model.Granja;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Reglas de autorización por perfil y por dueño. Toda la identidad sale del token (Authentication),
 * nunca de parámetros que mande la app.
 */
@Component
public class Acceso {

    public String email(Authentication a) {
        return a.getName();
    }

    private boolean tiene(Authentication a, String rol) {
        return a.getAuthorities().stream().anyMatch(g -> g.getAuthority().equals("ROLE_" + rol));
    }

    /** Perfiles de la empresa: ven los datos de todos los clientes. */
    public boolean esInterno(Authentication a) {
        return tiene(a, "OPERARIO") || tiene(a, "SUPERVISOR") || tiene(a, "JEFATURA");
    }

    /** Crear, editar y borrar granjas, silos y alertas. */
    public boolean puedeGestionar(Authentication a) {
        return tiene(a, "CLIENTE") || tiene(a, "SUPERVISOR");
    }

    /** Registrar cargas, descargas y consumos. */
    public boolean puedeRegistrar(Authentication a) {
        return tiene(a, "CLIENTE") || tiene(a, "OPERARIO") || tiene(a, "SUPERVISOR");
    }

    /** Un cliente solo accede a lo suyo. Se responde 404 (y no 403) para no revelar que el recurso existe. */
    public void verificar(Granja granja, Authentication a) {
        if (!esInterno(a) && !granja.getOwnerEmail().equalsIgnoreCase(email(a))) {
            throw new NoEncontradoException("Recurso no encontrado");
        }
    }

    public void exigirGestion(Authentication a) {
        if (!puedeGestionar(a)) {
            throw new AccesoDenegadoException("Tu perfil no puede modificar este recurso");
        }
    }
}
