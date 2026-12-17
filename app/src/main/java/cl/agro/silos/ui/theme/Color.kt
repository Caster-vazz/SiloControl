package cl.agro.silos.ui.theme

import androidx.compose.ui.graphics.Color
import cl.agro.silos.data.SiloStatus

val GreenPrimary = Color(0xFF2E7D32)
val GreenContainer = Color(0xFFC8E6C9)
val GreenOnContainer = Color(0xFF0B3D0E)
val BrownSecondary = Color(0xFF6D4C41)
val BrownContainer = Color(0xFFEFDDD5)
val SurfaceLight = Color(0xFFF7FAF4)

val GreenPrimaryDark = Color(0xFF81C784)
val GreenContainerDark = Color(0xFF1B5E20)
val SurfaceDark = Color(0xFF111411)

// Colores por estado del silo (semáforo)
val StatusNormal = Color(0xFF2E7D32)
val StatusWarning = Color(0xFFF9A825)
val StatusCritical = Color(0xFFC62828)

fun statusColor(status: SiloStatus): Color = when (status) {
    SiloStatus.NORMAL -> StatusNormal
    SiloStatus.ADVERTENCIA -> StatusWarning
    SiloStatus.CRITICO -> StatusCritical
}

/** Color de texto con buen contraste sobre statusColor(). */
fun onStatusColor(status: SiloStatus): Color =
    if (status == SiloStatus.ADVERTENCIA) Color.Black else Color.White

fun statusLabel(status: SiloStatus): String = when (status) {
    SiloStatus.NORMAL -> "Normal"
    SiloStatus.ADVERTENCIA -> "Advertencia"
    SiloStatus.CRITICO -> "Crítico"
}
