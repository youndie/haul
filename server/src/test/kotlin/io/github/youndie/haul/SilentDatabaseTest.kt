package io.github.youndie.haul

import io.github.youndie.haul.db.DatabaseConfig
import io.github.youndie.haul.db.Databases
import io.github.youndie.haul.testing.PostgresHarness
import io.github.youndie.haul.testing.haulTest
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URI
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.test.fail
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTimedValue

/**
 * B-184: a database whose address stops answering — a network partition, packets dropped rather than refused — is an
 * outage like a stopped one. The driver is told how long a connection may take to open, so a new connection fails
 * inside the pool's wait, with a cause, and [io.github.youndie.haul.db.FailFastDataSource] opens its window: a page
 * answers `503` within B-127's bound, and the next at once. Before, the driver waited on a silent address without an
 * end: the pool's creator hung, its timeouts carried no cause, every page waited out all of Exposed's tries, and a
 * server started against such an address never finished starting.
 */
class SilentDatabaseTest {
    @Test
    fun `a database that stops answering is an outage, each page answered within the bound`() {
        val database = PostgresHarness.freshDatabase()
        val real = PostgresHarness.config(database)
        val address = URI(real.url.removePrefix("jdbc:"))
        Partition(address.host, address.port).use { partition ->
            val dataSource =
                Databases.dataSource(real.copy(url = real.url.replace(":${address.port}/", ":${partition.port}/")))
            try {
                haulTest(dataSource = dataSource) {
                    assertEquals(HttpStatusCode.OK, get("/readyz").status, "the database answers before the partition")
                    assertEquals(HttpStatusCode.OK, get("/ui/home").status, "a page answers before the partition")

                    partition.silence()
                    // Past Hikari's half second without a check, so the pool asks its connections whether they are alive:
                    // a connection used a moment before the partition is a statement's to fail, not the pool's.
                    delay(1.seconds)

                    repeat(PAGES) { page ->
                        val (response, took) = measureTimedValue { withTimeoutOrNull(GIVE_UP) { get("/ui/home") } }
                        println("B-184 partition: page ${page + 1} answered ${response?.status?.value} in $took")
                        assertNotNull(response, "page ${page + 1} was not answered in $GIVE_UP")
                        assertEquals(HttpStatusCode.ServiceUnavailable, response.status)
                        assertTrue(took < PAGE_BOUND, "page ${page + 1} took $took, over $PAGE_BOUND")
                    }
                }
            } finally {
                dataSource.close()
                database.close()
            }
        }
    }

    /** As B-127 promised: a server started without its database exits at its first connection — here, in seconds. */
    @Test
    fun `a server whose database never answers fails to start within seconds`() {
        Partition(upstreamHost = null, upstreamPort = 0).use { silent ->
            silent.silence()
            var failure: Throwable? = null
            val starting =
                thread(isDaemon = true, name = "starting-against-silence") {
                    try {
                        Databases
                            .dataSource(
                                DatabaseConfig("jdbc:postgresql://127.0.0.1:${silent.port}/haul", "haul", "haul"),
                            ).close()
                    } catch (e: Exception) {
                        failure = e
                    }
                }
            val (_, took) = measureTimedValue { starting.join(START_BOUND.inWholeMilliseconds) }
            if (starting.isAlive) fail("the pool was still opening its first connection after $START_BOUND")
            println("B-184 start: the pool refused to start in $took: ${failure?.message}")
            assertNotNull(failure, "a pool started against a silent database")
        }
    }

    /**
     * A proxy in front of [upstreamHost]:[upstreamPort] that can be cut off: until [silence] it forwards both ways; after, nothing it
     * is sent is delivered, nothing comes back, and a new connection is taken and held without a word. With no [upstreamHost]
     * it forwards nowhere and is only ever silent. Nothing is closed until [close], as a partition closes nothing.
     */
    private class Partition(
        private val upstreamHost: String?,
        private val upstreamPort: Int,
    ) : AutoCloseable {
        @Volatile
        private var silent = false
        private val server = ServerSocket(0, 0, InetAddress.getLoopbackAddress())
        private val sockets = CopyOnWriteArrayList<Socket>()
        val port: Int get() = server.localPort

        private val acceptor =
            thread(isDaemon = true, name = "partition") {
                while (!server.isClosed) {
                    val client =
                        try {
                            server.accept()
                        } catch (_: IOException) {
                            return@thread
                        }
                    sockets += client
                    if (silent || upstreamHost == null) continue
                    val upstream = Socket(upstreamHost, upstreamPort).also { sockets += it }
                    pump(client.getInputStream(), upstream.getOutputStream())
                    pump(upstream.getInputStream(), client.getOutputStream())
                }
            }

        fun silence() {
            silent = true
        }

        private fun pump(
            from: InputStream,
            to: OutputStream,
        ) = thread(isDaemon = true, name = "partition-pump") {
            val buffer = ByteArray(BUFFER)
            try {
                while (true) {
                    val read = from.read(buffer)
                    if (read < 0) return@thread
                    // Silenced, what is read is dropped: sent, never delivered.
                    if (!silent) {
                        to.write(buffer, 0, read)
                        to.flush()
                    }
                }
            } catch (_: IOException) {
                // One side closed: the connection is over.
            }
        }

        override fun close() {
            server.close()
            sockets.forEach {
                try {
                    it.close()
                } catch (_: IOException) {
                    // Closed already from its other side.
                }
            }
            acceptor.join(1_000)
        }

        private companion object {
            const val BUFFER = 8 * 1024
        }
    }

    private companion object {
        const val PAGES = 3

        /** B-127's bound for a page in an outage, as `DatabaseOutageTest` holds it. */
        val PAGE_BOUND = 5.seconds

        /** Long past the bound, so a page that waits without an end fails the test instead of hanging it. */
        val GIVE_UP = 20.seconds

        val START_BOUND = 5.seconds
    }
}
