package cl.agro.silos.inventario.security;

import cl.agro.silos.inventario.error.ForbiddenException;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Arrays;

/** Autorización por rol: los datos del JWT los deja JwtAuthFilter en la solicitud. */
public final class RoleGuard {
    private RoleGuard() { }

    public static void require(HttpServletRequest request, String... rolesPermitidos) {
        Object rol = request.getAttribute(JwtAuthFilter.ATTR_ROL);
        if (rol == null || Arrays.stream(rolesPermitidos).noneMatch(r -> r.equals(rol))) {
            throw new ForbiddenException("No tienes permisos para esta acción");
        }
    }
}
