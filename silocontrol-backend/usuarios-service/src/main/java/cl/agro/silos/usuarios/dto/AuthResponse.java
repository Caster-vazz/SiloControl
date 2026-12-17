package cl.agro.silos.usuarios.dto;

/** Respuesta de registro y login: el token se envía en cada petición como "Authorization: Bearer ...". */
public record AuthResponse(String token, UsuarioResponse usuario) { }
