package cl.agro.silos.inventario.repository;

import cl.agro.silos.inventario.model.Silo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SiloRepository extends JpaRepository<Silo, Long> {
    List<Silo> findAllByOrderByCodigo();
    List<Silo> findByGranjaIdOrderByCodigo(Long granjaId);
    List<Silo> findByGranjaOwnerEmailOrderByCodigo(String ownerEmail);
    boolean existsByGranjaIdAndCodigoIgnoreCase(Long granjaId, String codigo);
}
