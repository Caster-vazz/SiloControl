package cl.agro.silos.inventario;

import cl.agro.silos.inventario.dto.MovimientoRequest;
import cl.agro.silos.inventario.dto.MovimientoResponse;
import cl.agro.silos.inventario.error.AccesoDenegadoException;
import cl.agro.silos.inventario.error.NoEncontradoException;
import cl.agro.silos.inventario.error.ReglaNegocioException;
import cl.agro.silos.inventario.model.Alerta;
import cl.agro.silos.inventario.model.Granja;
import cl.agro.silos.inventario.model.Movimiento;
import cl.agro.silos.inventario.model.Silo;
import cl.agro.silos.inventario.model.TipoMovimiento;
import cl.agro.silos.inventario.repository.AlertaRepository;
import cl.agro.silos.inventario.repository.MovimientoRepository;
import cl.agro.silos.inventario.repository.SiloRepository;
import cl.agro.silos.inventario.service.Acceso;
import cl.agro.silos.inventario.service.MovimientoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MovimientoServiceTest {

    private SiloRepository silos;
    private MovimientoRepository movimientos;
    private AlertaRepository alertas;
    private MovimientoService service;
    private Silo silo;

    private final Authentication dueno = new TestingAuthenticationToken("cliente@silos.cl", null, "ROLE_CLIENTE");
    private final Authentication otroCliente = new TestingAuthenticationToken("otro@silos.cl", null, "ROLE_CLIENTE");
    private final Authentication operario = new TestingAuthenticationToken("operario@silos.cl", null, "ROLE_OPERARIO");
    private final Authentication jefatura = new TestingAuthenticationToken("jefatura@silos.cl", null, "ROLE_JEFATURA");

    @BeforeEach
    void setUp() {
        silos = mock(SiloRepository.class);
        movimientos = mock(MovimientoRepository.class);
        alertas = mock(AlertaRepository.class);
        service = new MovimientoService(silos, movimientos, alertas, new Acceso());

        Granja granja = new Granja("Granja Test", "RM", "cliente@silos.cl");
        silo = new Silo(granja, "S1-1", 1000.0, 200.0);          // 20 % = advertencia
        when(silos.findById(1L)).thenReturn(Optional.of(silo));
        when(movimientos.save(any(Movimiento.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void un_consumo_descuenta_del_nivel_y_guarda_el_movimiento() {
        MovimientoResponse r = service.registrar(1L, new MovimientoRequest(TipoMovimiento.CONSUMO, 50.0), dueno);
        assertEquals(150.0, silo.getNivelKg(), 0.001);
        assertEquals(150.0, r.nivelResultanteKg(), 0.001);
        verify(movimientos).save(any(Movimiento.class));
    }

    @Test
    void una_carga_suma_al_nivel() {
        service.registrar(1L, new MovimientoRequest(TipoMovimiento.CARGA, 300.0), dueno);
        assertEquals(500.0, silo.getNivelKg(), 0.001);
    }

    @Test
    void una_carga_sobre_la_capacidad_se_rechaza_y_no_cambia_nada() {
        assertThrows(ReglaNegocioException.class,
                () -> service.registrar(1L, new MovimientoRequest(TipoMovimiento.CARGA, 900.0), dueno));
        assertEquals(200.0, silo.getNivelKg(), 0.001);
        verify(movimientos, never()).save(any(Movimiento.class));
    }

    @Test
    void una_descarga_mayor_al_nivel_se_rechaza() {
        assertThrows(ReglaNegocioException.class,
                () -> service.registrar(1L, new MovimientoRequest(TipoMovimiento.DESCARGA, 500.0), dueno));
    }

    @Test
    void pasar_a_critico_crea_una_alerta() {
        service.registrar(1L, new MovimientoRequest(TipoMovimiento.CONSUMO, 100.0), dueno);   // 20 % -> 10 %
        verify(alertas).save(any(Alerta.class));
    }

    @Test
    void seguir_en_critico_no_duplica_la_alerta() {
        Silo critico = new Silo(new Granja("G", "RM", "cliente@silos.cl"), "S1-2", 1000.0, 100.0);   // 10 %
        when(silos.findById(2L)).thenReturn(Optional.of(critico));
        service.registrar(2L, new MovimientoRequest(TipoMovimiento.CONSUMO, 10.0), dueno);
        verify(alertas, never()).save(any(Alerta.class));
    }

    @Test
    void un_cliente_no_puede_tocar_el_silo_de_otro() {
        assertThrows(NoEncontradoException.class,
                () -> service.registrar(1L, new MovimientoRequest(TipoMovimiento.CONSUMO, 10.0), otroCliente));
    }

    @Test
    void un_operario_puede_registrar_en_cualquier_silo() {
        service.registrar(1L, new MovimientoRequest(TipoMovimiento.CONSUMO, 10.0), operario);
        assertEquals(190.0, silo.getNivelKg(), 0.001);
    }

    @Test
    void jefatura_solo_consulta_y_no_puede_registrar() {
        assertThrows(AccesoDenegadoException.class,
                () -> service.registrar(1L, new MovimientoRequest(TipoMovimiento.CONSUMO, 10.0), jefatura));
    }
}
