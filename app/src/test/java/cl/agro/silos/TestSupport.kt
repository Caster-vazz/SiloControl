package cl.agro.silos

import cl.agro.silos.data.Silo
import cl.agro.silos.data.TransactionRunner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** Reemplaza Dispatchers.Main por uno de pruebas (los ViewModel usan viewModelScope). */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}

/** Transacción de mentira: ejecuta el bloque directamente (sin Room). */
class FakeTransactionRunner : TransactionRunner {
    override suspend fun <T> run(block: suspend () -> T): T = block()
}

fun testSilo(
    id: Long = 1,
    farmId: Long = 1,
    code: String = "S1-1",
    capacity: Double = 20_000.0,
    current: Double = 10_000.0,
    updatedAt: Long = 0L
) = Silo(id, farmId, code, capacity, current, updatedAt)

fun jsonBody(json: String): ResponseBody = json.toResponseBody("application/json".toMediaType())
fun emptyBody(): ResponseBody = "".toResponseBody(null)
