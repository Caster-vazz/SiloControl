package cl.agro.silos.device

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * Recurso nativo #2: cámara.
 * Se usa el contrato TakePicture del sistema con un FileProvider, por lo que la app
 * NO necesita el permiso CAMERA (la foto la toma la app de cámara del dispositivo
 * y solo recibe acceso a un archivo propio mediante un URI temporal).
 */
object CameraHelper {

    fun newPhotoUri(context: Context): Uri {
        val dir = File(context.filesDir, "photos").apply { mkdirs() }
        val file = File.createTempFile("evidencia_", ".jpg", dir)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
