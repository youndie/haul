package io.github.youndie.haul.testing

import kotlinx.coroutines.Job
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * B-186: an application whose test failed is stopped all the same — Ktor's `testApplication` leaves it running, its
 * loops writing into a database the test has closed for as long as the JVM lives.
 */
class StoppingTestApplicationTest {
    @Test
    fun `an application whose test failed is stopped`() {
        var job: Job? = null
        val failure =
            runCatching {
                stoppingTestApplication {
                    application { job = coroutineContext[Job] }
                    startApplication()
                    error("the test's own failure")
                }
            }.exceptionOrNull()

        assertEquals("the test's own failure", failure?.message, "the test's failure is the one it reports")
        assertTrue(assertNotNull(job, "the application never started").isCancelled, "the application is still running")
    }

    @Test
    fun `an application whose test passed is stopped`() {
        var job: Job? = null

        stoppingTestApplication {
            application { job = coroutineContext[Job] }
            startApplication()
        }

        assertTrue(assertNotNull(job, "the application never started").isCancelled, "the application is still running")
    }
}
