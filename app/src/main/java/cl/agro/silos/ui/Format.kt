package cl.agro.silos.ui

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val CL: Locale = Locale.forLanguageTag("es-CL")

fun Double.asKg(): String = "%,.0f kg".format(CL, this)
fun Double.asPercent(): String = "%.1f%%".format(CL, this)
fun Long.asDateTime(): String = SimpleDateFormat("dd/MM HH:mm", CL).format(Date(this))
