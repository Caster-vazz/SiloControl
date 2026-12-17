package cl.agro.silos.inventario;

import cl.agro.silos.inventario.model.EstadoSilo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EstadoSiloTest {

    @Test void sobre_30_es_normal() { assertEquals(EstadoSilo.NORMAL, EstadoSilo.desde(50.0)); }
    @Test void exactamente_30_es_normal() { assertEquals(EstadoSilo.NORMAL, EstadoSilo.desde(30.0)); }
    @Test void entre_15_y_30_es_advertencia() { assertEquals(EstadoSilo.ADVERTENCIA, EstadoSilo.desde(20.0)); }
    @Test void exactamente_15_es_advertencia() { assertEquals(EstadoSilo.ADVERTENCIA, EstadoSilo.desde(15.0)); }
    @Test void bajo_15_es_critico() { assertEquals(EstadoSilo.CRITICO, EstadoSilo.desde(14.9)); }
    @Test void silo_vacio_es_critico() { assertEquals(EstadoSilo.CRITICO, EstadoSilo.desde(0.0)); }
}
