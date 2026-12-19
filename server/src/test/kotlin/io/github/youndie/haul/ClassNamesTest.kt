package io.github.youndie.haul

import io.github.youndie.haul.feature.about.domain.StackNumbers
import java.io.File
import java.util.zip.ZipFile
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * B-182: no two classes of the server or the contract have names that differ only in case. On a file system that
 * ignores case (macOS, Windows) their class files are one file, the second compiled overwrites the first, and the
 * build is broken in a way no compiler reports: `StackNumbers.StartUp` and `StackNumbers.Startup` made the numbers
 * page fail with `NoClassDefFoundError (wrong name)` on a Mac, and every test that walks the pages with it.
 *
 * Read from the compiled output, so it sees what the compiler wrote. It can only fail where both files exist — on
 * Linux, where CI runs it; on a Mac the second has already replaced the first.
 */
class ClassNamesTest {
    @Test
    fun `no two classes of the server or the contract differ only in case`() {
        val names = (classNames(StackNumbers::class.java) + classNames(ErrorCode::class.java)).distinct()
        assertTrue(names.size > 100, "too few classes read to say anything: ${names.size}")

        val clashes = names.groupBy { it.lowercase() }.values.filter { it.size > 1 }

        assertTrue(clashes.isEmpty(), "class names that differ only in case: $clashes")
    }

    /** Every class file under the root package in the directory or jar [anchor] was loaded from. */
    private fun classNames(anchor: Class<*>): List<String> {
        val location =
            File(
                anchor.protectionDomain.codeSource.location
                    .toURI(),
            )
        val paths =
            if (location.isDirectory) {
                location
                    .walkTopDown()
                    .filter { it.isFile }
                    .map { it.relativeTo(location).invariantSeparatorsPath }
                    .toList()
            } else {
                ZipFile(location).use { zip ->
                    zip
                        .entries()
                        .asSequence()
                        .map { it.name }
                        .toList()
                }
            }
        return paths.filter { it.startsWith(ROOT) && it.endsWith(".class") }
    }

    private companion object {
        const val ROOT = "io/github/youndie/haul/"
    }
}
