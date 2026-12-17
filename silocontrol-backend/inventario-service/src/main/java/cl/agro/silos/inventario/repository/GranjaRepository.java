package cl.agro.silos.inventario.repository;

import cl.agro.silos.inventario.model.Granja;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GranjaRepository extends JpaRepository<Granja, Long> {
    List<Granja> findAllByOrderByNombre();
    List<Granja> findByOwnerEmailOrderByNombre(String ownerEmail);
}
