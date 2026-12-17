package cl.agro.silos.inventario.service;

import cl.agro.silos.inventario.dto.Dtos.MovimientoDto;
import cl.agro.silos.inventario.dto.Dtos.MovimientoRequest;
import cl.agro.silos.inventario.error.NotFoundException;
import cl.agro.silos.inventario.model.Movimiento;
import cl.agro.silos.inventario.model.Silo;
import cl.agro.silos.inventario.model.TipoMovimiento;
import cl.agro.silos.inventario.repo.MovimientoRepository;
import cl.agro.silos.inventario.repo.SiloRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MovimientoService {

    private final SiloRepository silos;
    private final MovimientoRepository movimientos;

    public MovimientoService(SiloRepository silos, MovimientoRepository movimientos) {
        this.silos = silos;
        this.movimientos = movimientos;
    }

    public static MovimientoDto aDto(Movimiento m) {
        return new MovimientoDto(m.getId(), m.getSiloId(), m.getTipo().name(), m.getKg(),
                m.getNivelResultanteKg(), m.getMomentoMs());
    }

    @Transactional(readOnly = true)
    public List<MovimientoDto> listar(Long siloId) {
        List<Movimiento> lista = (siloId == null)
                ? movimientos.findAllByOrderByMomentoMsAsc()
                : movimientos.findBySiloIdOrderByMomentoMsAsc(siloId);
        return lista.stream().map(MovimientoService::aDto).toList();
    }

    /** Aplica el movimiento al nivel del silo (regla de negocio vive aquí, no en el controlador). */
    @Transactional
    public MovimientoDto registrar(MovimientoRequest r) {
        Silo silo = silos.findById(r.siloId()).orElseThrow(() -> new NotFoundException("Silo no encontrado"));

        double nuevoNivel = (r.tipo() == TipoMovimiento.CARGA)
                ? silo.getNivelKg() + r.kg()
                : silo.getNivelKg() - r.kg();
        if (nuevoNivel > silo.getCapacidadKg()) {
            throw new IllegalArgumentException("La carga supera la capacidad del silo");
        }
        if (nuevoNivel < 0) {
            throw new IllegalArgumentException("El silo no tiene esa cantidad de alimento");
        }

        long ahora = System.currentTimeMillis();
        silo.setNivelKg(nuevoNivel);
        silo.setActualizadoEn(ahora);
        silos.save(silo);

        return aDto(movimientos.save(new Movimiento(silo.getId(), r.tipo(), r.kg(), nuevoNivel, ahora)));
    }
}
