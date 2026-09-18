package com.example.editor

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class EditorShareTest {
    @Test fun `quick targets include only installed exported compatible apps and empty list has More fallback`() = kotlinx.coroutines.test.runTest {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val result = ExportResult(Uri.parse("content://media/external/images/1"), 1, 1, 1, "image/png", "photo.png")
        assertTrue(EditorShare.targets(context, result).isEmpty())
        val pm = org.robolectric.Shadows.shadowOf(context.packageManager)
        fun target(pkg: String, exported: Boolean) = android.content.pm.ResolveInfo().apply {
            activityInfo = android.content.pm.ActivityInfo().apply {
                packageName = pkg; name = "$pkg.Share"; this.exported = exported
                applicationInfo = android.content.pm.ApplicationInfo().apply { packageName = pkg }
            }
            nonLocalizedLabel = pkg
        }
        pm.addResolveInfoForIntent(EditorShare.intent(result), listOf(target("com.whatsapp", true),
            target("com.instagram.android", false), target("unrequested.app", true)))
        val targets = EditorShare.targets(context, result)
        assertEquals(listOf("com.whatsapp"), targets.map { it.component.packageName })
        assertNull(EditorShare.intent(result).component) // More is never locked to a quick target.
    }
    @Test fun `sharing grants only content URI read access with exact MIME and resolved target`() {
        val result = ExportResult(Uri.parse("content://media/external/downloads/42"), 100, 200, 999,
            "application/pdf", "photo.pdf")
        val target = EditorShareTarget("Installed app", ComponentName("test.app", "test.app.Share"))
        val intent = EditorShare.intent(result, target)
        assertEquals(Intent.ACTION_SEND, intent.action)
        assertEquals("application/pdf", intent.type)
        assertEquals(result.uri, intent.clipData!!.getItemAt(0).uri)
        assertEquals(Intent.FLAG_GRANT_READ_URI_PERMISSION, intent.flags)
        assertEquals(target.component, intent.component)
        assertNull(EditorShare.intent(result).component)
    }
    @Test fun `unsafe file URI does not escape through sharing`() {
        assertThrows(IllegalArgumentException::class.java) {
            EditorShare.intent(ExportResult(Uri.parse("file:///private.jpg"), 1, 1, 1, "image/jpeg", "private.jpg"))
        }
    }
}
