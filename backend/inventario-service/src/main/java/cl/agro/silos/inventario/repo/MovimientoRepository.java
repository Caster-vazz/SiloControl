package cl.agro.silos.inventario.repo;

import cl.agro.silos.inventario.model.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    List<Movimiento> findAllByOrderByMomentoMsAsc();
    List<Movimiento> findBySiloIdOrderByMomentoMsAsc(Long siloId);
    void deleteBySiloId(Long siloId);
}
