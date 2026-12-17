package cl.agro.silos.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import cl.agro.silos.data.SiloStatus
import cl.agro.silos.data.SiloThresholds
import cl.agro.silos.ui.theme.StatusNormal
import cl.agro.silos.ui.theme.onStatusColor
import cl.agro.silos.ui.theme.statusColor
import cl.agro.silos.ui.theme.statusLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Campo de formulario con validación visual: ícono a la izquierda, ícono de estado a la
 * derecha (error / válido), borde rojo y mensaje animado bajo el campo.
 * El mensaje de error llega ya calculado desde el ViewModel (la lógica no vive aquí).
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    error: String?,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onDone: () -> Unit = {},
    isPassword: Boolean = false,
    suffix: String? = null
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val suffixContent: (@androidx.compose.runtime.Composable () -> Unit)? =
        suffix?.let { s -> { Text(s) } }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        trailingIcon = {
            when {
                isPassword -> IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña"
                    )
                }
                error != null -> Icon(
                    Icons.Default.Error, contentDescription = "Campo con error",
                    tint = MaterialTheme.colorScheme.error
                )
                value.isNotBlank() -> Icon(
                    Icons.Default.CheckCircle, contentDescription = "Campo válido",
                    tint = StatusNormal
                )
                else -> Unit
            }
        },
        suffix = suffixContent,
        isError = error != null,
        supportingText = {
            AnimatedVisibility(
                visible = error != null,
                enter = fadeIn(tween(200)) + expandVertically(),
                exit = fadeOut(tween(150)) + shrinkVertically()
            ) { Text(error.orEmpty()) }
        },
        singleLine = true,
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation()
        else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = modifier.fillMaxWidth()
    )
}

/** Mensaje de error general de un formulario (aparece y desaparece con animación). */
@Composable
fun ErrorBanner(message: String?, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Error, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(message.orEmpty())
            }
        }
    }
}

/** Etiqueta de estado con color animado (verde / amarillo / rojo). */
@Composable
fun StatusChip(status: SiloStatus, modifier: Modifier = Modifier) {
    val background by animateColorAsState(statusColor(status), tween(400), label = "chip")
    Surface(
        color = background,
        contentColor = onStatusColor(status),
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            statusLabel(status),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/** Barra de nivel: se llena con animación al aparecer y al cambiar el nivel. */
@Composable
fun LevelBar(percent: Double, status: SiloStatus, modifier: Modifier = Modifier) {
    var target by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(percent) { target = (percent / 100).toFloat().coerceIn(0f, 1f) }
    val progress by animateFloatAsState(target, tween(900), label = "level")
    val color by animateColorAsState(statusColor(status), tween(500), label = "levelColor")

    LinearProgressIndicator(
        progress = { progress },
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp)),
        color = color,
        trackColor = MaterialTheme.colorScheme.surfaceVariant
    )
}

/**
 * Gráfico de historial de nivel (kg en el tiempo). La línea se dibuja con animación.
 * Las líneas punteadas marcan los umbrales de 15 % (crítico) y 30 % (advertencia).
 */
@Composable
fun LevelChart(
    points: List<Pair<Long, Double>>,
    capacityKg: Double,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val progress = remember { Animatable(0f) }

    LaunchedEffect(points) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(1000))
    }

    Canvas(modifier = modifier.fillMaxWidth().height(160.dp)) {
        if (points.size < 2 || capacityKg <= 0) return@Canvas
        val w = size.width
        val h = size.height
        val minT = points.first().first
        val span = (points.last().first - minT).coerceAtLeast(1L)

        fun x(t: Long) = (t - minT).toFloat() / span * w
        fun y(kg: Double) = h - (kg / capacityKg).toFloat().coerceIn(0f, 1f) * h

        listOf(SiloThresholds.CRITICAL_PERCENT, SiloThresholds.WARNING_PERCENT).map { it / 100 }.forEach { threshold ->
            val ly = y(capacityKg * threshold)
            drawLine(gridColor, Offset(0f, ly), Offset(w, ly), strokeWidth = 2f)
        }

        val path = Path()
        points.forEachIndexed { i, (t, kg) ->
            if (i == 0) path.moveTo(x(t), y(kg)) else path.lineTo(x(t), y(kg))
        }
        clipRect(right = w * progress.value) {
            drawPath(
                path, lineColor,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

/** Miniatura de una foto guardada (se decodifica reducida para no gastar memoria). */
@Composable
fun PhotoThumb(uri: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val options = BitmapFactory.Options().apply { inSampleSize = 4 }
                context.contentResolver.openInputStream(Uri.parse(uri))?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, options)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        val image = bitmap
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = "Foto de evidencia",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(Icons.Default.CameraAlt, contentDescription = null)
        }
    }
}
