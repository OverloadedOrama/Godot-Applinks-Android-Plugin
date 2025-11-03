package org.godotengine.applinks.plugin.android

import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import org.godotengine.godot.Godot
import org.godotengine.godot.plugin.GodotPlugin
import org.godotengine.godot.plugin.UsedByGodot

class Applinks(godot: Godot): GodotPlugin(godot) {

    override fun getPluginName() = BuildConfig.GODOT_PLUGIN_NAME

    @UsedByGodot
    fun getData(): String? {
        val url = getActivity()?.intent?.dataString
        getActivity()?.intent?.data = null
        return url
    }

    @UsedByGodot
    fun getFileFromContentUri(uriString: String): String? {
        val activity = getActivity() ?: return null
        val uri = android.net.Uri.parse(uriString)
        val contentResolver = activity.contentResolver

        // Try to get the original filename from the content resolver
        var filename: String? = null
        val cursor =
            contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                filename = it.getString(it.getColumnIndexOrThrow(android.provider.OpenableColumns.DISPLAY_NAME))
            }
        }
        val file = File(activity.cacheDir, filename)

        return try {
            contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

}
