package cl.agro.silos.inventario.web;

import cl.agro.silos.inventario.dto.Dtos.MovimientoDto;
import cl.agro.silos.inventario.dto.Dtos.MovimientoRequest;
import cl.agro.silos.inventario.security.RoleGuard;
import cl.agro.silos.inventario.service.MovimientoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Movimientos de carga, descarga y consumo. Registrar: OPERARIO o SUPERVISOR. */
@RestController
@RequestMapping("/api/movimientos")
public class MovimientoController {

    private final MovimientoService service;

    public MovimientoController(MovimientoService service) {
        this.service = service;
    }

    @GetMapping
    public List<MovimientoDto> listar(@RequestParam(required = false) Long siloId) {
        return service.listar(siloId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovimientoDto registrar(@Valid @RequestBody MovimientoRequest request, HttpServletRequest http) {
        RoleGuard.require(http, "OPERARIO", "SUPERVISOR");
        return service.registrar(request);
    }
}
