package cl.agro.silos.inventario.service;

import cl.agro.silos.inventario.dto.SiloRequest;
import cl.agro.silos.inventario.dto.SiloResponse;
import cl.agro.silos.inventario.dto.SiloUpdateRequest;
import cl.agro.silos.inventario.error.NoEncontradoException;
import cl.agro.silos.inventario.error.ReglaNegocioException;
import cl.agro.silos.inventario.model.Granja;
import cl.agro.silos.inventario.model.Silo;
import cl.agro.silos.inventario.repository.GranjaRepository;
import cl.agro.silos.inventario.repository.SiloRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SiloService {

    private final SiloRepository silos;
    private final GranjaRepository granjas;
    private final Acceso acceso;

    public SiloService(SiloRepository silos, GranjaRepository granjas, Acceso acceso) {
        this.silos = silos;
        this.granjas = granjas;
        this.acceso = acceso;
    }

    @Transactional(readOnly = true)
    public List<SiloResponse> listar(Long granjaId, Authentication auth) {
        List<Silo> lista;
        if (granjaId != null) {
            Granja g = granjas.findById(granjaId).orElseThrow(() -> new NoEncontradoException("Granja no encontrada"));
            acceso.verificar(g, auth);
            lista = silos.findByGranjaIdOrderByCodigo(granjaId);
        } else if (acceso.esInterno(auth)) {
            lista = silos.findAllByOrderByCodigo();
        } else {
            lista = silos.findByGranjaOwnerEmailOrderByCodigo(acceso.email(auth));
        }
        return lista.stream().map(SiloResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public SiloResponse obtener(Long id, Authentication auth) {
        return SiloResponse.de(buscar(id, auth));
    }

    @Transactional
    public SiloResponse crear(SiloRequest req, Authentication auth) {
        acceso.exigirGestion(auth);
        Granja granja = granjas.findById(req.granjaId())
                .orElseThrow(() -> new NoEncontradoException("Granja no encontrada"));
        acceso.verificar(granja, auth);

        String codigo = req.codigo().trim().toUpperCase();
        if (silos.existsByGranjaIdAndCodigoIgnoreCase(granja.getId(), codigo)) {
            throw new ReglaNegocioException("Ya existe un silo con ese código en la granja");
        }
        if (req.nivelInicialKg() > req.capacidadKg()) {
            throw new ReglaNegocioException("El nivel inicial no puede superar la capacidad");
        }
        return SiloResponse.de(silos.save(new Silo(granja, codigo, req.capacidadKg(), req.nivelInicialKg())));
    }

    @Transactional
    public SiloResponse actualizar(Long id, SiloUpdateRequest req, Authentication auth) {
        acceso.exigirGestion(auth);
        Silo silo = buscar(id, auth);

        String codigo = req.codigo().trim().toUpperCase();
        boolean cambiaCodigo = !codigo.equalsIgnoreCase(silo.getCodigo());
        if (cambiaCodigo && silos.existsByGranjaIdAndCodigoIgnoreCase(silo.getGranja().getId(), codigo)) {
            throw new ReglaNegocioException("Ya existe un silo con ese código en la granja");
        }
        if (req.capacidadKg() < silo.getNivelKg()) {
            throw new ReglaNegocioException("La capacidad no puede ser menor al nivel actual del silo");
        }
        silo.setCodigo(codigo);
        silo.setCapacidadKg(req.capacidadKg());
        return SiloResponse.de(silos.save(silo));
    }

    @Transactional
    public void eliminar(Long id, Authentication auth) {
        acceso.exigirGestion(auth);
        silos.delete(buscar(id, auth));
    }

    private Silo buscar(Long id, Authentication auth) {
        Silo s = silos.findById(id).orElseThrow(() -> new NoEncontradoException("Silo no encontrado"));
        acceso.verificar(s.getGranja(), auth);
        return s;
    }
}
