package cl.agro.silos.usuarios.model;

public enum Rol {
    CLIENTE,     // se crea desde la app (registro): dueño de sus propios silos
    OPERARIO,    // perfiles internos: los carga la empresa
    SUPERVISOR,
    JEFATURA
}
