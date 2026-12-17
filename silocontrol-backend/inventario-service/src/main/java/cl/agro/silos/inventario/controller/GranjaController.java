package cl.agro.silos.inventario.controller;

import cl.agro.silos.inventario.dto.GranjaRequest;
import cl.agro.silos.inventario.dto.GranjaResponse;
import cl.agro.silos.inventario.service.GranjaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/granjas")
public class GranjaController {

    private final GranjaService service;

    public GranjaController(GranjaService service) {
        this.service = service;
    }

    @GetMapping
    public List<GranjaResponse> listar(Authentication auth) {
        return service.listar(auth);
    }

    @GetMapping("/{id}")
    public GranjaResponse obtener(@PathVariable Long id, Authentication auth) {
        return service.obtener(id, auth);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GranjaResponse crear(@Valid @RequestBody GranjaRequest req, Authentication auth) {
        return service.crear(req, auth);
    }

    @PutMapping("/{id}")
    public GranjaResponse actualizar(@PathVariable Long id, @Valid @RequestBody GranjaRequest req, Authentication auth) {
        return service.actualizar(id, req, auth);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, Authentication auth) {
        service.eliminar(id, auth);
    }
}
