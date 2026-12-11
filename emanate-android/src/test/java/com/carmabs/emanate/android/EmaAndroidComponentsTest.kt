package com.carmabs.emanate.android

import com.carmabs.emanate.android.configuration.Android
import com.carmabs.emanate.android.logging.EmaAndroidDataClassPrinter
import com.carmabs.emanate.android.permission.InfoDialogType
import com.carmabs.emanate.core.error.EmaErrorPolicy
import com.carmabs.emanate.core.model.EmaConfiguration
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EmaAndroidConfigurationTest {

    @Test
    fun `android configuration uses the android implementations`() {
        val configuration = EmaConfiguration.Android(debug = true)
        assertSame(Dispatchers.Main.immediate, configuration.dispatchers.main)
        assertSame(Dispatchers.IO, configuration.dispatchers.io)
        assertIs<EmaAndroidDataClassPrinter>(configuration.printer)
    }

    @Test
    fun `android configuration logs and throws only in debug`() {
        val debug = EmaConfiguration.Android(debug = true)
        assertNotNull(debug.logger)
        assertSame(EmaErrorPolicy.Throw, debug.errorPolicy)

        val release = EmaConfiguration.Android(debug = false)
        assertNull(release.logger)
        assertIs<EmaErrorPolicy.Catch>(release.errorPolicy)
    }
}

class EmaAndroidDataClassPrinterTest {

    private enum class Role { ADMIN }
    private data class Address(val street: String)
    private data class User(
        val name: String,
        val role: Role,
        val tags: List<String>,
        val extra: Map<String, Int>,
        val address: Address?,
        val id: UUID
    )
    private class Node(val name: String) {
        var next: Node? = null
    }

    @Test
    fun `objects are printed with their fields indented`() {
        val output = EmaAndroidDataClassPrinter().print(
            User("Ana", Role.ADMIN, listOf("a", "b"), mapOf("x" to 1), Address("Main"), UUID(0, 1))
        )
        assertTrue(output.startsWith("User("))
        assertTrue(output.contains("name = \"Ana\""))
        assertTrue(output.contains("Role.ADMIN"))
        assertTrue(output.contains("\"a\""))
        assertTrue(output.contains("\"x\" -> 1"))
        assertTrue(output.contains("Address("))
        assertTrue(output.contains("00000000-0000-0000-0000-000000000001"))
    }

    @Test
    fun `atomic values, nulls and long strings`() {
        val printer = EmaAndroidDataClassPrinter(indent = 4, wrappedLineWidth = 10)
        assertEquals("1\n", printer.print(1))
        assertEquals("null\n", printer.print(null))
        assertTrue(printer.print("a long text that needs several lines").lines().size > 2)
        assertEquals("[\n]\n", printer.print(emptyList<Int>()))
        assertTrue(printer.print(listOf(1, 2)).contains("1,"))
    }

    @Test
    fun `cyclic references are detected`() {
        val first = Node("first")
        val second = Node("second").also { it.next = first }
        first.next = second
        assertTrue(EmaAndroidDataClassPrinter().print(first).contains("cyclic reference detected"))
    }
}

@RunWith(RobolectricTestRunner::class)
class EmaAndroidSmallComponentsTest {

    @Test
    fun `the default info dialog keeps its texts`() {
        val dialog = InfoDialogType.Default("title", "message")
        assertEquals("title", dialog.title)
        assertEquals("message", dialog.message)
    }
}
