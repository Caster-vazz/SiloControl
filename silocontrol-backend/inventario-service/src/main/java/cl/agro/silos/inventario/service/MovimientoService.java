package cl.agro.silos.inventario.service;

import cl.agro.silos.inventario.dto.MovimientoRequest;
import cl.agro.silos.inventario.dto.MovimientoResponse;
import cl.agro.silos.inventario.error.AccesoDenegadoException;
import cl.agro.silos.inventario.error.NoEncontradoException;
import cl.agro.silos.inventario.error.ReglaNegocioException;
import cl.agro.silos.inventario.model.Alerta;
import cl.agro.silos.inventario.model.EstadoSilo;
import cl.agro.silos.inventario.model.Movimiento;
import cl.agro.silos.inventario.model.Silo;
import cl.agro.silos.inventario.model.TipoMovimiento;
import cl.agro.silos.inventario.repository.AlertaRepository;
import cl.agro.silos.inventario.repository.MovimientoRepository;
import cl.agro.silos.inventario.repository.SiloRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class MovimientoService {

    private final SiloRepository silos;
    private final MovimientoRepository movimientos;
    private final AlertaRepository alertas;
    private final Acceso acceso;

    public MovimientoService(SiloRepository silos, MovimientoRepository movimientos,
                             AlertaRepository alertas, Acceso acceso) {
        this.silos = silos;
        this.movimientos = movimientos;
        this.alertas = alertas;
        this.acceso = acceso;
    }

    /**
     * Registra una carga, descarga o consumo. Todo ocurre en UNA transacción: se actualiza el silo,
     * se guarda el movimiento y, si el silo cruza a crítico, se crea la alerta (o nada se guarda).
     */
    @Transactional
    public MovimientoResponse registrar(Long siloId, MovimientoRequest req, Authentication auth) {
        Silo silo = silos.findById(siloId).orElseThrow(() -> new NoEncontradoException("Silo no encontrado"));
        acceso.verificar(silo.getGranja(), auth);
        if (!acceso.puedeRegistrar(auth)) {
            throw new AccesoDenegadoException("Tu perfil no puede registrar movimientos");
        }

        double kg = req.kg();
        double nuevoNivel = req.tipo() == TipoMovimiento.CARGA ? silo.getNivelKg() + kg : silo.getNivelKg() - kg;
        if (nuevoNivel > silo.getCapacidadKg()) {
            throw new ReglaNegocioException("La carga supera la capacidad del silo");
        }
        if (nuevoNivel < 0) {
            throw new ReglaNegocioException("El silo no tiene esa cantidad de alimento");
        }

        EstadoSilo antes = silo.estado();
        Instant ahora = Instant.now();
        silo.registrarNivel(nuevoNivel, ahora);
        EstadoSilo despues = silo.estado();
        silos.save(silo);

        Movimiento mov = movimientos.save(new Movimiento(silo, req.tipo(), kg, nuevoNivel, ahora));

        // La alerta se crea solo al CRUZAR a crítico, no en cada movimiento mientras siga crítico.
        if (antes != EstadoSilo.CRITICO && despues == EstadoSilo.CRITICO) {
            String mensaje = "Silo " + silo.getCodigo() + " en nivel crítico ("
                    + String.format(Locale.US, "%.1f", silo.porcentaje()) + "%). Requiere reposición.";
            alertas.save(new Alerta(silo, mensaje, ahora));
        }
        return MovimientoResponse.de(mov);
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponse> listar(Long siloId, Authentication auth) {
        Silo silo = silos.findById(siloId).orElseThrow(() -> new NoEncontradoException("Silo no encontrado"));
        acceso.verificar(silo.getGranja(), auth);
        return movimientos.findBySiloIdOrderByFechaDesc(siloId).stream().map(MovimientoResponse::de).toList();
    }
}
