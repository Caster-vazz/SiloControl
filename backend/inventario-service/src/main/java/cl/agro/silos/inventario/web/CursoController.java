package cl.agro.silos.inventario.web;

import cl.agro.silos.inventario.model.Curso;
import cl.agro.silos.inventario.repo.CursoRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cursos")
public class CursoController {

    private final CursoRepository repository;

    public CursoController(CursoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Curso> listar() {
        return repository.findAll();
    }
}
