package io.github.youndie.haul.testing

import kotlin.test.Test
import kotlin.test.assertEquals

/** B-188: the suite's container keeps only the databases still open, not every one the suite ever made. */
class PostgresHarnessTest {
    @Test
    fun `a database whose pool was closed is dropped when the next one opens`() {
        val first = PostgresHarness.freshDatabase()
        val withFirst = PostgresHarness.databasesInContainer()
        first.close()

        PostgresHarness.freshDatabase().use {
            assertEquals(
                withFirst,
                PostgresHarness.databasesInContainer(),
                "the closed database is still in the container",
            )
        }
    }
}
