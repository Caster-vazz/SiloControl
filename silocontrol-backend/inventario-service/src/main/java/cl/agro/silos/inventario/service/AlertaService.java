package cl.agro.silos.inventario.service;

import cl.agro.silos.inventario.dto.AlertaResponse;
import cl.agro.silos.inventario.error.NoEncontradoException;
import cl.agro.silos.inventario.model.Alerta;
import cl.agro.silos.inventario.repository.AlertaRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlertaService {

    private final AlertaRepository alertas;
    private final Acceso acceso;

    public AlertaService(AlertaRepository alertas, Acceso acceso) {
        this.alertas = alertas;
        this.acceso = acceso;
    }

    @Transactional(readOnly = true)
    public List<AlertaResponse> listar(Authentication auth) {
        List<Alerta> lista = acceso.esInterno(auth)
                ? alertas.findAllByOrderByFechaDesc()
                : alertas.findBySiloGranjaOwnerEmailOrderByFechaDesc(acceso.email(auth));
        return lista.stream().map(AlertaResponse::de).toList();
    }

    @Transactional
    public AlertaResponse marcarLeida(Long id, Authentication auth) {
        Alerta a = buscar(id, auth);
        a.marcarLeida();
        return AlertaResponse.de(alertas.save(a));
    }

    @Transactional
    public void eliminar(Long id, Authentication auth) {
        acceso.exigirGestion(auth);
        alertas.delete(buscar(id, auth));
    }

    private Alerta buscar(Long id, Authentication auth) {
        Alerta a = alertas.findById(id).orElseThrow(() -> new NoEncontradoException("Alerta no encontrada"));
        acceso.verificar(a.getSilo().getGranja(), auth);
        return a;
    }
}
