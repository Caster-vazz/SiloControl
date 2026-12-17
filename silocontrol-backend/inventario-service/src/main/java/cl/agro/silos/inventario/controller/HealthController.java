package cl.agro.silos.inventario.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    /** Pública: sirve para comprobar desde la app o el navegador que el servicio está arriba. */
    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("estado", "ok", "servicio", "inventario-service");
    }
}
