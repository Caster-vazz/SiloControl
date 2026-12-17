package cl.agro.silos.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SiloStatusTest {

    private fun silo(pct: Double, cap: Double = 1000.0) =
        Silo(1, 1, "S1-1", cap, cap * pct / 100, 0L)

    @Test fun porcentaje_se_calcula_sobre_la_capacidad() =
        assertEquals(25.0, silo(25.0).percent(), 0.001)

    @Test fun sobre_30_es_normal() =
        assertEquals(SiloStatus.NORMAL, silo(50.0).status())

    @Test fun exactamente_30_es_normal() =
        assertEquals(SiloStatus.NORMAL, silo(30.0).status())

    @Test fun entre_15_y_30_es_advertencia() =
        assertEquals(SiloStatus.ADVERTENCIA, silo(20.0).status())

    @Test fun exactamente_15_es_advertencia() =
        assertEquals(SiloStatus.ADVERTENCIA, silo(15.0).status())

    @Test fun bajo_15_es_critico() =
        assertEquals(SiloStatus.CRITICO, silo(10.0).status())

    @Test fun silo_vacio_es_critico() =
        assertEquals(SiloStatus.CRITICO, silo(0.0).status())

    @Test fun capacidad_cero_no_divide_por_cero() =
        assertEquals(0.0, silo(0.0, cap = 0.0).percent(), 0.001)
}
