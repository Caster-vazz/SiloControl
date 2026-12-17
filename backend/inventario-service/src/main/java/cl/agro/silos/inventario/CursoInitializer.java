package cl.agro.silos.inventario;

import cl.agro.silos.inventario.model.Curso;
import cl.agro.silos.inventario.repo.CursoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class CursoInitializer implements CommandLineRunner {

    private final CursoRepository repository;

    public CursoInitializer(CursoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {

        if (repository.count() == 0) {

            repository.save(
                new Curso("Kotlin", "Informatica")
            );

            repository.save(
                new Curso("Python", "Ciencia de Datos")
            );
        }
    }
}