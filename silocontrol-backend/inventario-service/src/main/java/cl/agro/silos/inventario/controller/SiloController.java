package cl.agro.silos.inventario.controller;

import cl.agro.silos.inventario.dto.SiloRequest;
import cl.agro.silos.inventario.dto.SiloResponse;
import cl.agro.silos.inventario.dto.SiloUpdateRequest;
import cl.agro.silos.inventario.service.SiloService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/silos")
public class SiloController {

    private final SiloService service;

    public SiloController(SiloService service) {
        this.service = service;
    }

    @GetMapping
    public List<SiloResponse> listar(@RequestParam(required = false) Long granjaId, Authentication auth) {
        return service.listar(granjaId, auth);
    }

    @GetMapping("/{id}")
    public SiloResponse obtener(@PathVariable Long id, Authentication auth) {
        return service.obtener(id, auth);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SiloResponse crear(@Valid @RequestBody SiloRequest req, Authentication auth) {
        return service.crear(req, auth);
    }

    @PutMapping("/{id}")
    public SiloResponse actualizar(@PathVariable Long id, @Valid @RequestBody SiloUpdateRequest req, Authentication auth) {
        return service.actualizar(id, req, auth);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, Authentication auth) {
        service.eliminar(id, auth);
    }
}
