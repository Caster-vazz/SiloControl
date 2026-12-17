package cl.agro.silos.inventario.error;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}
