package com.example.editor

import android.content.ClipData
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class EditorShareTarget(val label: String, val component: ComponentName)

object EditorShare {
    fun intent(result: ExportResult, target: EditorShareTarget? = null): Intent {
        require(result.uri.scheme == "content") { "This saved file cannot be shared securely" }
        return Intent(Intent.ACTION_SEND).apply {
            type = result.mimeType
            putExtra(Intent.EXTRA_STREAM, result.uri)
            clipData = ClipData.newRawUri(result.filename, result.uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            component = target?.component
        }
    }

    suspend fun targets(context: Context, result: ExportResult): List<EditorShareTarget> = withContext(Dispatchers.IO) {
        val preferred = listOf("com.instagram.android", "com.whatsapp", "com.facebook.katana",
            "com.twitter.android", "com.pinterest", "com.linkedin.android", "com.facebook.orca")
        context.packageManager.queryIntentActivities(intent(result), PackageManager.MATCH_DEFAULT_ONLY)
            .filter { it.activityInfo.exported && it.activityInfo.packageName in preferred }
            .distinctBy { it.activityInfo.packageName }
            .sortedBy { preferred.indexOf(it.activityInfo.packageName) }
            .map { EditorShareTarget(it.loadLabel(context.packageManager).toString(),
                ComponentName(it.activityInfo.packageName, it.activityInfo.name)) }
    }

    fun launch(context: Context, result: ExportResult, target: EditorShareTarget? = null) {
        try {
            val send = intent(result, target)
            context.startActivity(if (target == null) Intent.createChooser(send, "Share photo or document") else send)
        } catch (_: android.content.ActivityNotFoundException) {
            if (target != null) launch(context, result) else unavailable(context)
        } catch (_: SecurityException) {
            if (target != null) launch(context, result) else unavailable(context)
        } catch (_: IllegalArgumentException) { unavailable(context) }
    }

    private fun unavailable(context: Context) {
        Toast.makeText(context, "No compatible sharing app is available. Your saved file is safe.", Toast.LENGTH_LONG).show()
    }
}
