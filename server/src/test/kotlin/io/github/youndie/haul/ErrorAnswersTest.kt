package io.github.youndie.haul

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.spi.ILoggingEvent
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.github.youndie.haul.testing.CANVAS_NOW
import io.github.youndie.haul.testing.ERROR_ANSWERS_LOG
import io.github.youndie.haul.testing.SAGA_CLOCK
import io.github.youndie.haul.testing.SeededDatabase
import io.github.youndie.haul.testing.capturingLog
import io.github.youndie.haul.testing.stoppingTestApplication
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.install
import io.ktor.server.cio.CIO
import io.ktor.server.engine.embeddedServer
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.sse.SSE
import io.ktor.server.sse.SSEServerContent
import io.ktor.server.sse.ServerSSESession
import io.ktor.server.sse.heartbeat
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import io.ktor.sse.ServerSentEvent
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.net.Socket
import java.sql.SQLException
import java.sql.SQLTransientConnectionException
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * What the catch-all answers (B-32): a code always with the status `status(code)` gives it, a bug
 * apart from an outage, a malformed request apart from both — and only the bug reported, with its stack in the log
 * (B-148): a client's error and an outage are lines at `info` with no stack.
 */
class ErrorAnswersTest {
    @Test
    fun `an unexpected failure is 500 internal, reported, with nothing of the exception in the body`() =
        errorAnswersTest { reported, lines ->
            val response = client.get("/test/bug")

            assertEquals(HttpStatusCode.InternalServerError, response.status)
            assertEquals(ErrorCode.Internal, response.errorBody().code)
            assertFalse(SECRET in response.bodyAsText(), response.bodyAsText())
            assertEquals(IllegalStateException::class, reported.single()::class)
            assertEquals(SECRET, reported.single().message)
            val line = lines.single()
            assertEquals(Level.ERROR, line.level)
            assertNotNull(line.throwableProxy, "a bug is logged with its stack")
        }

    @Test
    fun `the assembled application answers an unexpected failure with 500 internal`() =
        stoppingTestApplication {
            application {
                haulModule(SeededDatabase.dataSource, CANVAS_NOW, commit = "test", sagaClock = SAGA_CLOCK)
                routing { throwing() }
            }
            val response = client.get("/test/bug")

            assertEquals(HttpStatusCode.InternalServerError, response.status)
            assertEquals(ErrorCode.Internal, response.errorBody().code)
            assertFalse(SECRET in response.bodyAsText(), response.bodyAsText())
        }

    /**
     * Ktor throws this itself for a query or a path it cannot decode, before any handler of ours runs. The sender's
     * fault, not the store's (B-148): on the stand they were guests' mangled links, a katcher group each.
     */
    @Test
    fun `a malformed request keeps Ktor's 400, as validation_failed, and is not reported`() =
        errorAnswersTest { reported, lines ->
            val response = client.get("/test/malformed")

            assertEquals(HttpStatusCode.BadRequest, response.status)
            assertEquals(ErrorCode.ValidationFailed, response.errorBody().code)
            assertTrue(reported.isEmpty(), "a client's malformed request was reported: $reported")
            assertQuietLine(lines.single(), "400")
        }

    @Test
    fun `Ktor's 404 keeps its status and is not reported`() =
        errorAnswersTest { reported, lines ->
            val response = client.get("/test/not-found")

            assertEquals(HttpStatusCode.NotFound, response.status)
            assertTrue(reported.isEmpty(), "a client's 404 was reported: $reported")
            assertQuietLine(lines.single(), "404")
        }

    /** An outage is not a defect of the store, and each page it fails would file the same report (B-148). */
    @Test
    fun `a pool with no connection to give is 503 unavailable, not reported, logged without a stack`() =
        errorAnswersTest { reported, lines ->
            val response = client.get("/test/no-connection")

            assertEquals(HttpStatusCode.ServiceUnavailable, response.status)
            assertEquals(ErrorCode.Unavailable, response.errorBody().code)
            assertTrue(reported.isEmpty(), "an outage was reported: $reported")
            assertQuietLine(lines.single(), "503")
        }

    @Test
    fun `a refused connection is 503 unavailable however deep it was wrapped, with its cause in the line`() =
        errorAnswersTest { reported, lines ->
            val response = client.get("/test/connection-refused")

            assertEquals(HttpStatusCode.ServiceUnavailable, response.status)
            assertEquals(ErrorCode.Unavailable, response.errorBody().code)
            assertTrue(reported.isEmpty(), "an outage was reported: $reported")
            val line = lines.single()
            assertQuietLine(line, "503")
            assertTrue("Connection to 127.0.0.1:1 refused." in line.formattedMessage, line.formattedMessage)
        }

    /**
     * A connection the database ended is the outage, in each of the states it ends one with (B-189, B-191): shut down,
     * as a pool hands it out after a fast stop; crashed; still starting up.
     */
    @Test
    fun `a connection the database terminated is 503 unavailable, not reported`() {
        for (state in TERMINATED.keys) {
            errorAnswersTest { reported, lines ->
                val response = client.get("/test/connection-terminated/$state")

                assertEquals(HttpStatusCode.ServiceUnavailable, response.status, state)
                assertEquals(ErrorCode.Unavailable, response.errorBody().code, state)
                assertTrue(reported.isEmpty(), "$state: an outage was reported: $reported")
                assertQuietLine(lines.single(), "503")
            }
        }
    }

    /** A statement the database refused is a bug of ours, not an outage: «unavailable» would say «retry». */
    @Test
    fun `a failed statement is 500 internal, not unavailable`() =
        errorAnswersTest { _, _ ->
            val response = client.get("/test/statement-failed")

            assertEquals(HttpStatusCode.InternalServerError, response.status)
            assertEquals(ErrorCode.Internal, response.errorBody().code)
        }

    /** Cancellation is Ktor's to finish — a timeout is its `504` — and not a bug to report. */
    @Test
    fun `a timed-out call is not answered or reported as a bug`() =
        errorAnswersTest { reported, _ ->
            val response = client.get("/test/timeout")

            assertEquals(HttpStatusCode.GatewayTimeout, response.status)
            assertTrue(reported.isEmpty(), reported.toString())
        }

    /** The whole path: Hikari's timeout, wrapped by Exposed, through a real screen route. */
    @Test
    fun `a database that cannot be reached makes a screen 503 unavailable`() {
        val unreachable =
            HikariDataSource(
                HikariConfig().apply {
                    jdbcUrl = "jdbc:postgresql://127.0.0.1:1/haul"
                    driverClassName = "org.postgresql.Driver"
                    connectionTimeout = 250
                    initializationFailTimeout = -1
                    maximumPoolSize = 1
                },
            )
        unreachable.use {
            stoppingTestApplication {
                application { haulModule(it, CANVAS_NOW, commit = "test", sagaClock = SAGA_CLOCK) }
                val response = client.get("/ui/home")

                assertEquals(HttpStatusCode.ServiceUnavailable, response.status, response.bodyAsText())
                assertEquals(ErrorCode.Unavailable, response.errorBody().code)
            }
        }
    }

    /**
     * B-110: a reader leaving the order page closes its update stream, and the next write meets a broken pipe —
     * the heartbeat's, or a frame's, which Ktor rethrows wrapped. Neither is a failure of ours to report.
     * Over a real socket: the test engine never breaks a pipe.
     */
    @Test
    fun `a client that leaves a stream is not reported whichever write meets the closed connection`() {
        val byHeartbeat =
            streamed(leaves = true) {
                heartbeat { period = BEAT }
                awaitCancellation()
            }
        assertTrue(byHeartbeat.isEmpty(), "the heartbeat's write was reported: $byHeartbeat")

        val byFrame =
            streamed(leaves = true) {
                while (true) {
                    send(ServerSentEvent(data = "frame"))
                    delay(BEAT)
                }
            }
        assertTrue(byFrame.isEmpty(), "a frame's write was reported: $byFrame")
    }

    /** The control: a stream that fails of its own while its client listens is a bug, reported as any other. */
    @Test
    fun `a stream that fails while its client listens is still reported`() {
        val reported =
            streamed(leaves = false) {
                send(ServerSentEvent(data = "frame"))
                throw IllegalStateException(SECRET)
            }
        assertEquals(IllegalStateException::class, reported.single()::class)
    }

    /**
     * What is reported while [handle] streams over CIO to a client on a raw socket that reads the start of the
     * answer and then, when it [leaves], closes the connection — or else waits for the server to end the call.
     */
    private fun streamed(
        leaves: Boolean,
        handle: suspend ServerSSESession.() -> Unit,
    ): List<Throwable> {
        val reported = CopyOnWriteArrayList<Throwable>()
        val finished = CompletableDeferred<Unit>()
        val server =
            embeddedServer(CIO, port = 0) {
                install(SSE)
                install(StatusPages) { unexpectedFailures(report = { reported += it }) }
                routing {
                    get("/test/stream") {
                        currentCoroutineContext().job.invokeOnCompletion { finished.complete(Unit) }
                        call.respond(SSEServerContent(call, handle))
                    }
                }
            }.start(wait = false)
        try {
            val port =
                runBlocking {
                    server.engine
                        .resolvedConnectors()
                        .first()
                        .port
                }
            Socket("127.0.0.1", port).use { socket ->
                socket.getOutputStream().write("GET /test/stream HTTP/1.1\r\nHost: haul\r\n\r\n".toByteArray())
                check(socket.getInputStream().read(ByteArray(64)) > 0) { "the stream did not start" }
                if (!leaves) runBlocking { withTimeout(10.seconds) { finished.await() } }
            }
            runBlocking { withTimeout(10.seconds) { finished.await() } }
        } finally {
            server.stop(gracePeriodMillis = 0, timeoutMillis = 2_000)
        }
        return reported
    }

    /** The catch-all alone over [throwing]'s routes: what it [reported] and the [lines] it logged. */
    private fun errorAnswersTest(
        block: suspend ApplicationTestBuilder.(reported: List<Throwable>, lines: List<ILoggingEvent>) -> Unit,
    ) = capturingLog(ERROR_ANSWERS_LOG) { lines ->
        testApplication {
            val reported = CopyOnWriteArrayList<Throwable>()
            application {
                install(StatusPages) { unexpectedFailures(report = { reported += it }) }
                routing { throwing() }
            }
            block(reported, lines)
        }
    }

    /** A line at `info` naming the [status] answered, with no stack: what a refusal that is no defect leaves. */
    private fun assertQuietLine(
        line: ILoggingEvent,
        status: String,
    ) {
        assertEquals(Level.INFO, line.level, line.formattedMessage)
        assertTrue("→ $status" in line.formattedMessage, line.formattedMessage)
        assertNull(line.throwableProxy, "logged with a stack: ${line.formattedMessage}")
    }

    private fun Route.throwing() {
        get("/test/bug") { throw IllegalStateException(SECRET) }
        get("/test/malformed") { throw BadRequestException("Url decode failed for /ui/search?q=%zz") }
        get("/test/not-found") { throw NotFoundException("no such thing") }
        get("/test/no-connection") {
            throw SQLTransientConnectionException(
                "HikariPool-1 - Connection is not available, request timed out after 30000ms.",
            )
        }
        get("/test/connection-refused") {
            throw RuntimeException("transaction failed", SQLException("Connection to 127.0.0.1:1 refused.", "08001"))
        }
        get("/test/connection-terminated/{state}") {
            val state = call.parameters["state"]!!
            throw RuntimeException("transaction failed", SQLException(TERMINATED.getValue(state), state))
        }
        get("/test/statement-failed") { throw SQLException("duplicate key value violates unique constraint", "23505") }
        get("/test/timeout") { withTimeout(1) { delay(10_000) } }
    }

    /** The body a code arrives in, checked against the status it came with: the pair is the contract. */
    private suspend fun HttpResponse.errorBody(): ErrorBody =
        haulWireJson.decodeFromString(ErrorBody.serializer(), bodyAsText()).also {
            assertEquals(status(it.code), status, "code ${it.code} came with $status")
        }

    private companion object {
        const val SECRET = "relation \"haul_secret_table\" does not exist"

        val BEAT = 30.milliseconds

        /** What PostgreSQL says when it ends a connection, by SQLSTATE: each must read as the outage. */
        val TERMINATED =
            mapOf(
                "57P01" to "FATAL: terminating connection due to unexpected postmaster exit",
                "57P02" to "FATAL: terminating connection because of crash of another server process",
                "57P03" to "FATAL: the database system is starting up",
            )
    }
}
