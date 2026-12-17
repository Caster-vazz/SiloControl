package cl.agro.silos.inventario.repository;

import cl.agro.silos.inventario.model.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {
    List<Alerta> findAllByOrderByFechaDesc();
    List<Alerta> findBySiloGranjaOwnerEmailOrderByFechaDesc(String ownerEmail);
}
