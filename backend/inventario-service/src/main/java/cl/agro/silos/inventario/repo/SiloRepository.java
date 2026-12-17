package cl.agro.silos.inventario.repo;

import cl.agro.silos.inventario.model.Silo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SiloRepository extends JpaRepository<Silo, Long> {
    List<Silo> findAllByOrderByGranjaIdAscCodigoAsc();
    boolean existsByCodigoIgnoreCase(String codigo);
    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);
}
