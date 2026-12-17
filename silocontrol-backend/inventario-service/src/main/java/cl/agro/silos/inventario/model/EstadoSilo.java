package cl.agro.silos.inventario.model;

/** Estado de un silo según su porcentaje de llenado (mismos umbrales que la app móvil). */
public enum EstadoSilo {
    NORMAL, ADVERTENCIA, CRITICO;

    public static final double UMBRAL_CRITICO = 15.0;
    public static final double UMBRAL_ADVERTENCIA = 30.0;

    public static EstadoSilo desde(double porcentaje) {
        if (porcentaje < UMBRAL_CRITICO) return CRITICO;
        if (porcentaje < UMBRAL_ADVERTENCIA) return ADVERTENCIA;
        return NORMAL;
    }
}
