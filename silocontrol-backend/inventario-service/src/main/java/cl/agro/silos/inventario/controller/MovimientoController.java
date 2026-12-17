package cl.agro.silos.inventario.controller;

import cl.agro.silos.inventario.dto.MovimientoRequest;
import cl.agro.silos.inventario.dto.MovimientoResponse;
import cl.agro.silos.inventario.service.MovimientoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/silos/{siloId}/movimientos")
public class MovimientoController {

    private final MovimientoService service;

    public MovimientoController(MovimientoService service) {
        this.service = service;
    }

    @GetMapping
    public List<MovimientoResponse> listar(@PathVariable Long siloId, Authentication auth) {
        return service.listar(siloId, auth);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovimientoResponse registrar(@PathVariable Long siloId, @Valid @RequestBody MovimientoRequest req,
                                        Authentication auth) {
        return service.registrar(siloId, req, auth);
    }
}
