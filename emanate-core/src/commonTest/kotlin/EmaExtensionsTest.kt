import com.carmabs.emanate.core.extension.toEmaResult
import com.carmabs.emanate.core.extension.toEmaText
import com.carmabs.emanate.core.extension.toNonNull
import com.carmabs.emanate.core.extension.toScope
import com.carmabs.emanate.core.manager.PermissionState
import com.carmabs.emanate.core.manager.areAllPermissionsGranted
import com.carmabs.emanate.core.manager.areAllPermissionsStateGranted
import com.carmabs.emanate.core.manager.isPermissionGranted
import com.carmabs.emanate.core.model.EmaText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers

class EmaBooleanAndStringExtensionsTest {

    @Test
    fun `string null checks`() {
        assertEquals("a", ("a" as String?).toNonNull())
        assertEquals("", (null as String?).toNonNull())
        assertEquals("x", (null as String?).toNonNull("x"))
    }

    @Test
    fun `toEmaText keeps the arguments`() {
        assertEquals(EmaText.text("Hi %s"), "Hi %s".toEmaText())
        assertEquals(EmaText.text("Hi %s", "Ana"), "Hi %s".toEmaText("Ana"))
    }
}

class EmaListExtensionsTest {

    private val list = listOf(1, 2, 3, 4, 5)
}

class EmaPermissionExtensionsTest {

    @Test
    fun `state permission maps`() {
        val permissions = mapOf("a" to PermissionState.GRANTED, "b" to PermissionState.NOT_GRANTED)
        assertFalse(permissions.areAllPermissionsStateGranted())
        assertTrue(mapOf("a" to PermissionState.GRANTED).areAllPermissionsStateGranted())
        assertFalse(emptyMap<String, PermissionState>().areAllPermissionsStateGranted())
    }

    @Test
    fun `boolean permission maps`() {
        val permissions = mapOf("a" to true, "b" to false)
        assertTrue(permissions.isPermissionGranted("a"))
        assertFalse(permissions.isPermissionGranted("b"))
        assertFalse(permissions.isPermissionGranted("c"))
        assertFalse(permissions.areAllPermissionsGranted())
        assertTrue(mapOf("a" to true).areAllPermissionsGranted())
        assertFalse(emptyMap<String, Boolean>().areAllPermissionsGranted())
    }
}

class EmaResultExtensionsTest {

    @Test
    fun `kotlin result is converted to EmaResult`() {
        assertEquals(1, Result.success(1).toEmaResult { "error" }.getOrNull())
        assertEquals(
            "boom",
            Result.failure<Int>(IllegalStateException("boom")).toEmaResult { it.message }.getFailureOrNull()
        )
    }

    @Test
    fun `coroutine context to scope`() {
        assertEquals(
            Dispatchers.Default,
            Dispatchers.Default.toScope().coroutineContext[kotlin.coroutines.ContinuationInterceptor]
        )
    }
}
