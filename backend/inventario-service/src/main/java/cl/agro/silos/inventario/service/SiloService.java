package cl.agro.silos.inventario.service;

import cl.agro.silos.inventario.dto.Dtos.SiloDto;
import cl.agro.silos.inventario.dto.Dtos.SiloRequest;
import cl.agro.silos.inventario.error.ConflictException;
import cl.agro.silos.inventario.error.NotFoundException;
import cl.agro.silos.inventario.model.Movimiento;
import cl.agro.silos.inventario.model.Silo;
import cl.agro.silos.inventario.model.TipoMovimiento;
import cl.agro.silos.inventario.repo.GranjaRepository;
import cl.agro.silos.inventario.repo.MovimientoRepository;
import cl.agro.silos.inventario.repo.SiloRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SiloService {

    private final SiloRepository silos;
    private final GranjaRepository granjas;
    private final MovimientoRepository movimientos;

    public SiloService(SiloRepository silos, GranjaRepository granjas, MovimientoRepository movimientos) {
        this.silos = silos;
        this.granjas = granjas;
        this.movimientos = movimientos;
    }

    public static SiloDto aDto(Silo s) {
        return new SiloDto(s.getId(), s.getGranjaId(), s.getCodigo(), s.getCapacidadKg(),
                s.getNivelKg(), s.getActualizadoEn());
    }

    @Transactional(readOnly = true)
    public List<SiloDto> listar() {
        return silos.findAllByOrderByGranjaIdAscCodigoAsc().stream().map(SiloService::aDto).toList();
    }

    @Transactional(readOnly = true)
    public SiloDto obtener(Long id) {
        return aDto(buscar(id));
    }

    @Transactional
    public SiloDto crear(SiloRequest r) {
        validarGranja(r.granjaId());
        String codigo = r.codigo().trim().toUpperCase();
        if (silos.existsByCodigoIgnoreCase(codigo)) {
            throw new ConflictException("Ya existe un silo con el código " + codigo);
        }
        if (r.nivelKg() > r.capacidadKg()) {
            throw new IllegalArgumentException("El nivel inicial no puede superar la capacidad");
        }
        Silo silo = silos.save(new Silo(r.granjaId(), codigo, r.capacidadKg(), r.nivelKg(), System.currentTimeMillis()));
        if (silo.getNivelKg() > 0) {
            movimientos.save(new Movimiento(silo.getId(), TipoMovimiento.CARGA, silo.getNivelKg(),
                    silo.getNivelKg(), silo.getActualizadoEn()));
        }
        return aDto(silo);
    }

    /** Cambia granja, código y capacidad. El nivel solo cambia mediante movimientos. */
    @Transactional
    public SiloDto actualizar(Long id, SiloRequest r) {
        Silo silo = buscar(id);
        validarGranja(r.granjaId());
        String codigo = r.codigo().trim().toUpperCase();
        if (silos.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new ConflictException("Ya existe un silo con el código " + codigo);
        }
        if (r.capacidadKg() < silo.getNivelKg()) {
            throw new IllegalArgumentException(
                    "La capacidad no puede ser menor al nivel actual (" + Math.round(silo.getNivelKg()) + " kg)");
        }
        silo.setGranjaId(r.granjaId());
        silo.setCodigo(codigo);
        silo.setCapacidadKg(r.capacidadKg());
        silo.setActualizadoEn(System.currentTimeMillis());
        return aDto(silos.save(silo));
    }

    @Transactional
    public void eliminar(Long id) {
        buscar(id);
        movimientos.deleteBySiloId(id);
        silos.deleteById(id);
    }

    private Silo buscar(Long id) {
        return silos.findById(id).orElseThrow(() -> new NotFoundException("Silo no encontrado"));
    }

    private void validarGranja(Long granjaId) {
        if (!granjas.existsById(granjaId)) {
            throw new IllegalArgumentException("La granja indicada no existe");
        }
    }
}
