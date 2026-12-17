package cl.agro.silos.usuarios.error;

public class CredencialesInvalidasException extends RuntimeException {
    public CredencialesInvalidasException() { super("Correo o contraseña incorrectos"); }
}
