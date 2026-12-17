package cl.agro.silos.domain

import cl.agro.silos.data.MovementType

/**
 * Reglas de validación de TODOS los formularios.
 * Kotlin puro: no depende de Compose ni de Android, así se prueba con tests unitarios.
 * Cada función devuelve el mensaje de error, o null si el valor es válido.
 */
object Validators {

    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val SILO_CODE = Regex("^[A-Za-z0-9-]{2,10}$")

    const val MIN_CAPACITY_KG = 1_000.0
    const val MAX_CAPACITY_KG = 100_000.0

    /** Acepta coma o punto decimal. Devuelve null si no es un número finito. */
    fun parseNumber(text: String): Double? =
        text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }

    fun email(value: String): String? = when {
        value.isBlank() -> "Ingresa tu correo"
        !EMAIL.matches(value.trim()) -> "Correo no válido (ej: usuario@silos.cl)"
        else -> null
    }

    fun password(value: String): String? = when {
        value.isEmpty() -> "Ingresa tu contraseña"
        value.length < 6 -> "Debe tener al menos 6 caracteres"
        else -> null
    }

    fun siloCode(value: String): String? = when {
        value.isBlank() -> "Ingresa un código para el silo"
        !SILO_CODE.matches(value.trim()) -> "Usa 2 a 10 letras, números o guiones"
        else -> null
    }

    fun capacity(value: String): String? {
        val n = parseNumber(value) ?: return if (value.isBlank()) "Ingresa la capacidad" else "Ingresa un número válido"
        return when {
            n < MIN_CAPACITY_KG -> "La capacidad mínima es ${MIN_CAPACITY_KG.toInt()} kg"
            n > MAX_CAPACITY_KG -> "La capacidad máxima es ${MAX_CAPACITY_KG.toInt()} kg"
            else -> null
        }
    }

    /** Al editar un silo, la capacidad no puede quedar bajo el nivel de alimento que ya tiene. */
    fun capacityAtLeastLevel(value: String, currentKg: Double): String? {
        capacity(value)?.let { return it }
        val n = parseNumber(value) ?: return null
        return if (n < currentKg) "No puede ser menor al nivel actual (${currentKg.toInt()} kg)" else null
    }

    fun initialLevel(value: String, capacityKg: Double?): String? {
        val n = parseNumber(value) ?: return if (value.isBlank()) "Ingresa el nivel inicial (0 si está vacío)" else "Ingresa un número válido"
        return when {
            n < 0 -> "El nivel no puede ser negativo"
            capacityKg != null && n > capacityKg -> "No puede superar la capacidad (${capacityKg.toInt()} kg)"
            else -> null
        }
    }

    /** Valida la cantidad de un movimiento contra el estado actual del silo. */
    fun movementKg(value: String, type: MovementType, currentKg: Double, capacityKg: Double): String? {
        val n = parseNumber(value) ?: return if (value.isBlank()) "Ingresa la cantidad en kg" else "Ingresa un número válido"
        return when {
            n <= 0 -> "La cantidad debe ser mayor a 0"
            type == MovementType.CARGA && currentKg + n > capacityKg ->
                "Supera la capacidad. Máximo a cargar: ${(capacityKg - currentKg).toInt()} kg"
            type != MovementType.CARGA && n > currentKg ->
                "El silo solo tiene ${currentKg.toInt()} kg disponibles"
            else -> null
        }
    }
}
