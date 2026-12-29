package com.example.voice

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipInputStream
import kotlin.coroutines.CoroutineContext

/** A speech model from the Vosk project (Apache 2.0), downloaded once and then used offline. */
data class VoiceModel(val language: String, val title: String, val file: String, val sizeMb: Int)

/** The speech models Goat voice typing can use, and where they live on the phone. */
object VoiceModels {
    val all = listOf(
        VoiceModel("en", "English", "vosk-model-small-en-us-0.15", 40),
        VoiceModel("fr", "Français", "vosk-model-small-fr-0.22", 41),
        VoiceModel("ar", "العربية (تونسي)", "vosk-model-small-ar-tn-0.1-linto", 158),
    )

    /** Download progress from 0 to 100, by language, while one is running. */
    val progress = mutableStateMapOf<String, Int>()
    val problems = mutableStateMapOf<String, String>()
    private val jobs = HashMap<String, Job>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    /** The model for a keyboard language such as "en_gb", or null when there is none. */
    fun forLanguage(code: String): VoiceModel? {
        val language = code.substringBefore('_').substringBefore('-')
        return all.firstOrNull { it.language == language }
    }

    // Kept out of backups: the models are large and can be downloaded again.
    fun folder(context: Context, model: VoiceModel) = File(context.noBackupFilesDir, "voice/${model.file}")

    fun isReady(context: Context, model: VoiceModel) = folder(context, model).isDirectory

    /** Runs on its own, so leaving the screen does not stop it. */
    fun download(context: Context, model: VoiceModel) {
        if (jobs[model.language]?.isActive == true) return
        val app = context.applicationContext
        problems.remove(model.language)
        progress[model.language] = 0
        jobs[model.language] = scope.launch {
            try {
                withContext(Dispatchers.IO) { fetch(app, model, coroutineContext) }
            } catch (e: IOException) {
                problems[model.language] = "Download failed. Check the internet and free space, then try again."
            } finally {
                progress.remove(model.language)
            }
        }
    }

    fun cancel(model: VoiceModel) {
        jobs[model.language]?.cancel()
    }

    fun delete(context: Context, model: VoiceModel) {
        folder(context, model).deleteRecursively()
    }

    private fun fetch(context: Context, model: VoiceModel, job: CoroutineContext) {
        val target = folder(context, model)
        val parent = target.parentFile ?: throw IOException("No folder")
        val partial = File(parent, "${model.file}.part")
        partial.deleteRecursively()
        if (!partial.mkdirs()) throw IOException("Cannot create folder")
        val connection = URL("https://alphacephei.com/vosk/models/${model.file}.zip").openConnection() as HttpURLConnection
        connection.connectTimeout = 20_000
        connection.readTimeout = 30_000
        try {
            if (connection.responseCode != 200) throw IOException("Server said ${connection.responseCode}")
            val total = connection.contentLengthLong.takeIf { it > 0 } ?: (model.sizeMb * 1024L * 1024L)
            var read = 0L
            var shown = 0
            val counted = object : java.io.FilterInputStream(connection.inputStream) {
                override fun read(b: ByteArray, off: Int, len: Int): Int {
                    job.ensureActive()
                    val n = super.read(b, off, len)
                    if (n > 0) {
                        read += n
                        val percent = (read * 100 / total).toInt().coerceAtMost(99)
                        if (percent != shown) {
                            shown = percent
                            scope.launch { if (model.language in progress) progress[model.language] = percent }
                        }
                    }
                    return n
                }
            }
            unzip(counted, partial)
            target.deleteRecursively()
            if (!partial.renameTo(target)) throw IOException("Cannot save the model")
        } finally {
            connection.disconnect()
            partial.deleteRecursively()
        }
    }

    /** Unpacks into [into], leaving out the single folder that wraps everything in the zip. */
    fun unzip(input: InputStream, into: File) {
        var files = 0
        ZipInputStream(input).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val name = entry.name.substringAfter('/', "")
                if (name.isEmpty() || entry.isDirectory) continue
                val file = File(into, name)
                if (!file.canonicalPath.startsWith(into.canonicalPath + File.separator)) {
                    throw IOException("Unsafe file name in the download")
                }
                file.parentFile?.mkdirs()
                file.outputStream().use { zip.copyTo(it) }
                files++
            }
        }
        if (files == 0) throw IOException("The download was empty")
    }
}
