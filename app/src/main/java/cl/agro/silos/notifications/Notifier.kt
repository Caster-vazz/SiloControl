package cl.agro.silos.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import cl.agro.silos.data.Silo
import cl.agro.silos.data.percent

/**
 * Recurso nativo #1: notificaciones.
 * Se usa desde SiloRepository cuando un silo pasa a nivel crítico.
 */
class Notifier(context: Context) {

    private val appContext = context.applicationContext

    /** Se llama una vez al iniciar la app (AgroApp.onCreate). Obligatorio desde Android 8. */
    fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Alertas de silos", NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Avisos cuando un silo requiere reposición" }
            appContext.getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    fun canNotify(): Boolean = canNotify(appContext)

    @SuppressLint("MissingPermission") // el permiso se valida con canNotify()
    fun notifyCritical(silo: Silo) {
        if (!canNotify()) return // sin permiso: la app sigue funcionando, solo no avisa

        val launch = appContext.packageManager.getLaunchIntentForPackage(appContext.packageName)
            ?: return
        launch.putExtra(EXTRA_SILO_ID, silo.id)

        val pending = PendingIntent.getActivity(
            appContext, silo.id.toInt(), launch,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val text = "El silo ${silo.code} está al ${"%.1f".format(silo.percent())}% " +
                "de su capacidad. Requiere reposición."

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Nivel crítico: ${silo.code}")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()

        // Un id por silo: si vuelve a alertar, se actualiza en vez de duplicar.
        NotificationManagerCompat.from(appContext).notify(silo.id.toInt(), notification)
    }

    companion object {
        const val CHANNEL_ID = "alertas_silos"
        const val EXTRA_SILO_ID = "siloId"

        /** Android 13+ exige POST_NOTIFICATIONS en tiempo de ejecución. */
        fun canNotify(context: Context): Boolean {
            val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(
                        context, Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
            return granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }
}
