package cl.agro.silos.domain

import cl.agro.silos.data.MovementType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidatorsTest {

    // --- Correo y contraseña (login) ---
    @Test fun correo_vacio_da_error() = assertNotNull(Validators.email(""))
    @Test fun correo_sin_arroba_da_error() = assertNotNull(Validators.email("usuario.silos.cl"))
    @Test fun correo_valido_no_da_error() = assertNull(Validators.email("operario@silos.cl"))
    @Test fun clave_vacia_da_error() = assertNotNull(Validators.password(""))
    @Test fun clave_corta_da_error() = assertNotNull(Validators.password("abc"))
    @Test fun clave_de_6_caracteres_es_valida() = assertNull(Validators.password("abcdef"))

    // --- Número ---
    @Test fun acepta_coma_decimal() = assertEquals(12.5, Validators.parseNumber("12,5")!!, 0.001)
    @Test fun texto_no_es_numero() = assertNull(Validators.parseNumber("abc"))
    @Test fun infinito_no_es_numero_valido() = assertNull(Validators.parseNumber("Infinity"))

    // --- Alta de silo ---
    @Test fun codigo_vacio_da_error() = assertNotNull(Validators.siloCode(" "))
    @Test fun codigo_con_espacios_o_simbolos_da_error() = assertNotNull(Validators.siloCode("S 1#"))
    @Test fun codigo_valido() = assertNull(Validators.siloCode("S1-4"))
    @Test fun capacidad_bajo_el_minimo_da_error() = assertNotNull(Validators.capacity("500"))
    @Test fun capacidad_sobre_el_maximo_da_error() = assertNotNull(Validators.capacity("200000"))
    @Test fun capacidad_valida() = assertNull(Validators.capacity("20000"))
    @Test fun nivel_inicial_negativo_da_error() = assertNotNull(Validators.initialLevel("-1", 1000.0))
    @Test fun nivel_inicial_sobre_capacidad_da_error() = assertNotNull(Validators.initialLevel("1500", 1000.0))
    @Test fun nivel_inicial_cero_es_valido() = assertNull(Validators.initialLevel("0", 1000.0))

    // --- Movimientos ---
    @Test fun cantidad_cero_da_error() =
        assertNotNull(Validators.movementKg("0", MovementType.CONSUMO, 500.0, 1000.0))

    @Test fun cantidad_vacia_da_error() =
        assertNotNull(Validators.movementKg("", MovementType.CARGA, 500.0, 1000.0))

    @Test fun carga_que_supera_capacidad_da_error() =
        assertNotNull(Validators.movementKg("600", MovementType.CARGA, 500.0, 1000.0))

    @Test fun carga_justo_hasta_la_capacidad_es_valida() =
        assertNull(Validators.movementKg("500", MovementType.CARGA, 500.0, 1000.0))

    @Test fun consumo_mayor_al_nivel_da_error() =
        assertNotNull(Validators.movementKg("600", MovementType.CONSUMO, 500.0, 1000.0))

    @Test fun descarga_valida() =
        assertNull(Validators.movementKg("100,5", MovementType.DESCARGA, 500.0, 1000.0))

    // --- Edición de silo ---
    @Test fun capacidad_bajo_el_nivel_actual_da_error() =
        assertNotNull(Validators.capacityAtLeastLevel("5000", 8000.0))

    @Test fun capacidad_igual_al_nivel_actual_es_valida() =
        assertNull(Validators.capacityAtLeastLevel("8000", 8000.0))

    @Test fun capacidad_invalida_se_informa_antes_que_la_comparacion() =
        assertNotNull(Validators.capacityAtLeastLevel("abc", 8000.0))
}
