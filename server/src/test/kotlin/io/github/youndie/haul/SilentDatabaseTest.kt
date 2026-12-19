package io.github.youndie.haul

import io.github.youndie.haul.db.DatabaseConfig
import io.github.youndie.haul.db.Databases
import io.github.youndie.haul.testing.haulTest
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTimedValue

/**
 * B-184: a database whose address takes the connection and never answers — packets dropped by a partition, a proxy
 * in front of a stopped container — is an outage like a refused one: a page answers `503` within B-127's bound, and
 * the next page at once.
 */
class SilentDatabaseTest {
    @Test
    fun `a database that never answers is an outage answered within the bound`() {
        SilentDatabase().use { silent ->
            val dataSource = Databases.dataSource(DatabaseConfig("jdbc:postgresql://127.0.0.1:${silent.port}/haul", "haul", "haul"))
            dataSource.use {
                haulTest(dataSource = it) {
                    repeat(3) { page ->
                        val (response, took) = measureTimedValue { get("/ui/home") }
                        println("B-184 silent database: page ${page + 1} answered ${response.status.value} in $took")
                        assertEquals(HttpStatusCode.ServiceUnavailable, response.status)
                        assertTrue(took < PAGE_BOUND, "page ${page + 1} took $took, over $PAGE_BOUND")
                    }
                }
            }
        }
    }

    /** Accepts every connection and holds it open, saying nothing. */
    private class SilentDatabase : AutoCloseable {
        private val socket = ServerSocket(0, 0, InetAddress.getLoopbackAddress())
        private val held = CopyOnWriteArrayList<Socket>()
        val port: Int = socket.localPort
        private val acceptor =
            thread(isDaemon = true, name = "silent-database") {
                while (!socket.isClosed) {
                    try {
                        held += socket.accept()
                    } catch (_: IOException) {
                        return@thread
                    }
                }
            }

        override fun close() {
            socket.close()
            held.forEach { it.close() }
            acceptor.join(1_000)
        }
    }

    private companion object {
        /** B-127's bound for a page in an outage, as `DatabaseOutageTest` holds it. */
        val PAGE_BOUND = 5.seconds
    }
}
