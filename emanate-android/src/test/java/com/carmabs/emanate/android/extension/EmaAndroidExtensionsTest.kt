package com.carmabs.emanate.android.extension

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.test.core.app.ApplicationProvider
import com.carmabs.emanate.core.model.EmaText
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EmaResourceExtensionsTest {

    @Test
    fun `texts are resolved with the context`() {
        val ok = context.getString(android.R.string.ok)
        assertEquals(ok, EmaText.id(android.R.string.ok).string(context))
        assertEquals("Hi Ana", EmaText.text("Hi %s", "Ana").string(context))
        assertEquals("plain 50%", EmaText.text("plain 50%").string(context))
        assertEquals("$ok!", EmaText.composition(EmaText.id(android.R.string.ok), EmaText.text("!")).string(context))
        assertEquals(EmaText.id(android.R.string.ok), android.R.string.ok.toEmaText())
        assertEquals(EmaText.plural(1, 2, "x"), 1.toEmaText(2, "x"))
    }

    private val context = ApplicationProvider.getApplicationContext<Application>()
}

@RunWith(RobolectricTestRunner::class)
class EmaContextExtensionsTest {

    @Test
    fun `activities are found through context wrappers`() {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val wrapper = ContextWrapper(ContextWrapper(activity))
        assertSame(activity, wrapper.findActivity())
        assertSame(activity, wrapper.findComponentActivity())
    }

    @Test
    fun `contexts without activity fail`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertFailsWith<IllegalStateException> { context.findActivity() }
        assertFailsWith<IllegalStateException> { context.findComponentActivity() }
        val plainActivity = Robolectric.buildActivity(Activity::class.java).setup().get()
        assertFailsWith<IllegalStateException> { plainActivity.findComponentActivity() }
    }
}
