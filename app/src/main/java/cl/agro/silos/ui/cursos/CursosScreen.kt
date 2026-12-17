package cl.agro.silos.ui.cursos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.agro.silos.network.CursoDto
import cl.agro.silos.network.RetrofitClient
import kotlinx.coroutines.CancellationException

@Composable
fun CursosScreen() {

    var cursos by remember {
        mutableStateOf<List<CursoDto>>(emptyList())
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(Unit) {
        try {
            val respuesta =
                RetrofitClient.inventarioApi.obtenerCursos()

            if (respuesta.isSuccessful) {
                cursos = respuesta.body().orEmpty()
            } else {
                error = "Error HTTP: ${respuesta.code()}"
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.message ?: "Error de conexion"
        } finally {
            cargando = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Listado de cursos",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(Modifier.height(16.dp))

        if (cargando) {
            CircularProgressIndicator()
        }

        error?.let {
            Text("Error: $it")
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(cursos) { curso ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text("ID: ${curso.id}")
                        Text("Nombre: ${curso.nombre}")
                        Text("Carrera: ${curso.carrera}")
                    }
                }
            }
        }
    }
}