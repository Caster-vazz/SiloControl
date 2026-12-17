package cl.agro.silos.inventario.web;

import cl.agro.silos.inventario.dto.Dtos.SiloDto;
import cl.agro.silos.inventario.dto.Dtos.SiloRequest;
import cl.agro.silos.inventario.security.RoleGuard;
import cl.agro.silos.inventario.service.SiloService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** CRUD de silos. Leer: cualquier perfil. Crear, editar y eliminar: solo SUPERVISOR. */
@RestController
@RequestMapping("/api/silos")
public class SiloController {

    private final SiloService service;

    public SiloController(SiloService service) {
        this.service = service;
    }

    @GetMapping
    public List<SiloDto> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public SiloDto obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SiloDto crear(@Valid @RequestBody SiloRequest request, HttpServletRequest http) {
        RoleGuard.require(http, "SUPERVISOR");
        return service.crear(request);
    }

    @PutMapping("/{id}")
    public SiloDto actualizar(@PathVariable Long id, @Valid @RequestBody SiloRequest request, HttpServletRequest http) {
        RoleGuard.require(http, "SUPERVISOR");
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, HttpServletRequest http) {
        RoleGuard.require(http, "SUPERVISOR");
        service.eliminar(id);
    }
}
