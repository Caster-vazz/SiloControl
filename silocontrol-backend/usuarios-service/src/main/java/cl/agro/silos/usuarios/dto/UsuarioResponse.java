package cl.agro.silos.usuarios.dto;

import cl.agro.silos.usuarios.model.Rol;
import cl.agro.silos.usuarios.model.Usuario;

public record UsuarioResponse(Long id, String email, String nombre, Rol rol) {
    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getEmail(), u.getNombre(), u.getRol());
    }
}
