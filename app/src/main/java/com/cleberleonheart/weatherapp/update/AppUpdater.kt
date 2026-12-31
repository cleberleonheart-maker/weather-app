package com.cleberleonheart.weatherapp.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

sealed class UpdateDownload {
    data object Idle : UpdateDownload()
    data class Downloading(val progress: Float) : UpdateDownload()
    data class Ready(val file: File) : UpdateDownload()
    data class Failed(val message: String) : UpdateDownload()
}

object AppUpdater {

    private const val UPDATE_DIR = "update"
    private const val PART_SUFFIX = ".part"
    private const val APK_MIME = "application/vnd.android.package-archive"
    private const val FILE_PROVIDER_SUFFIX = ".fileprovider"

    fun updateDir(context: Context): File =
        File(context.cacheDir, UPDATE_DIR).apply { mkdirs() }

    fun updateFile(context: Context, version: String): File =
        File(updateDir(context), "$version.apk")

    fun partialFile(context: Context, version: String): File =
        File(updateDir(context), "$version.apk$PART_SUFFIX")

    fun readyFile(context: Context, version: String): File? =
        updateFile(context, version).takeIf { it.exists() && it.length() > 0 }

    fun canInstallPackages(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()

    fun manageInstallPermissionIntent(context: Context): Intent =
        Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    suspend fun download(
        context: Context,
        url: String,
        version: String,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val target = updateFile(context, version)
            if (target.exists() && target.length() > 0) return@runCatching target
            val part = partialFile(context, version)
            part.delete()
            val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 60_000
                instanceFollowRedirects = true
            }
            try {
                val status = connection.responseCode
                if (status !in 200..299) {
                    throw IOException("Update server responded with status $status")
                }
                val total = connection.contentLengthLong
                var received = 0L
                connection.inputStream.use { input ->
                    part.outputStream().use { output ->
                        val buffer = ByteArray(8192)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            received += read
                            if (total > 0) onProgress(progressFraction(received, total))
                        }
                    }
                }
                onProgress(1f)
                if (!part.renameTo(target)) {
                    part.delete()
                    throw IOException("Could not finalize the update download")
                }
                target
            } finally {
                connection.disconnect()
            }
        }
    }

    fun install(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}$FILE_PROVIDER_SUFFIX",
            file
        )
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            type = APK_MIME
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        context.startActivity(intent)
    }

    fun cleanup(context: Context) {
        runCatching {
            updateDir(context).listFiles()?.forEach { it.delete() }
        }
    }

    internal fun progressFraction(received: Long, total: Long): Float =
        if (total <= 0) 0f
        else (received.toDouble() / total.toDouble()).coerceIn(0.0, 1.0).toFloat()
}