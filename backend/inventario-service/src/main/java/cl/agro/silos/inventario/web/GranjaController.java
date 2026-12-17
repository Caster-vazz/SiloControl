package cl.agro.silos.inventario.web;

import cl.agro.silos.inventario.dto.Dtos.GranjaDto;
import cl.agro.silos.inventario.repo.GranjaRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/granjas")
public class GranjaController {

    private final GranjaRepository granjas;

    public GranjaController(GranjaRepository granjas) {
        this.granjas = granjas;
    }

    @GetMapping
    public List<GranjaDto> listar() {
        return granjas.findAllByOrderByNombreAsc().stream()
                .map(g -> new GranjaDto(g.getId(), g.getNombre(), g.getRegion(), g.getLatitud(), g.getLongitud()))
                .toList();
    }
}
