package cl.agro.silos.inventario.service;

import cl.agro.silos.inventario.dto.GranjaRequest;
import cl.agro.silos.inventario.dto.GranjaResponse;
import cl.agro.silos.inventario.error.NoEncontradoException;
import cl.agro.silos.inventario.model.Granja;
import cl.agro.silos.inventario.repository.GranjaRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GranjaService {

    private final GranjaRepository granjas;
    private final Acceso acceso;

    public GranjaService(GranjaRepository granjas, Acceso acceso) {
        this.granjas = granjas;
        this.acceso = acceso;
    }

    @Transactional(readOnly = true)
    public List<GranjaResponse> listar(Authentication auth) {
        List<Granja> lista = acceso.esInterno(auth)
                ? granjas.findAllByOrderByNombre()
                : granjas.findByOwnerEmailOrderByNombre(acceso.email(auth));
        return lista.stream().map(GranjaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public GranjaResponse obtener(Long id, Authentication auth) {
        return GranjaResponse.de(buscar(id, auth));
    }

    @Transactional
    public GranjaResponse crear(GranjaRequest req, Authentication auth) {
        acceso.exigirGestion(auth);
        Granja g = new Granja(req.nombre().trim(), req.region().trim(), duenoPara(req, auth));
        return GranjaResponse.de(granjas.save(g));
    }

    @Transactional
    public GranjaResponse actualizar(Long id, GranjaRequest req, Authentication auth) {
        acceso.exigirGestion(auth);
        Granja g = buscar(id, auth);
        g.setNombre(req.nombre().trim());
        g.setRegion(req.region().trim());
        g.setOwnerEmail(duenoPara(req, auth, g.getOwnerEmail()));
        return GranjaResponse.de(granjas.save(g));
    }

    @Transactional
    public void eliminar(Long id, Authentication auth) {
        acceso.exigirGestion(auth);
        granjas.delete(buscar(id, auth));
    }

    private Granja buscar(Long id, Authentication auth) {
        Granja g = granjas.findById(id).orElseThrow(() -> new NoEncontradoException("Granja no encontrada"));
        acceso.verificar(g, auth);
        return g;
    }

    /** El cliente siempre es dueño de lo que crea; un perfil interno puede indicar el dueño. */
    private String duenoPara(GranjaRequest req, Authentication auth) {
        return duenoPara(req, auth, acceso.email(auth));
    }

    private String duenoPara(GranjaRequest req, Authentication auth, String porDefecto) {
        boolean indicaDueno = req.ownerEmail() != null && !req.ownerEmail().isBlank();
        if (acceso.esInterno(auth) && indicaDueno) {
            return req.ownerEmail().trim().toLowerCase();
        }
        return porDefecto;
    }
}
