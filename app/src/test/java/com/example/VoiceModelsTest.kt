package com.example

import com.example.voice.VoiceModels
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class VoiceModelsTest {
    @get:Rule
    val temp = TemporaryFolder()

    private fun zip(vararg names: String) = ByteArrayOutputStream().also { out ->
        ZipOutputStream(out).use { zip ->
            names.forEach {
                zip.putNextEntry(ZipEntry(it))
                zip.write(it.toByteArray())
                zip.closeEntry()
            }
        }
    }.toByteArray().inputStream()

    @Test
    fun picksTheModelForTheKeyboardLanguage() {
        assertEquals("en", VoiceModels.forLanguage("en_gb")?.language)
        assertEquals("ar", VoiceModels.forLanguage("ar")?.language)
        assertNull(VoiceModels.forLanguage("es"))
    }

    @Test
    fun unzipDropsTheWrappingFolder() {
        val into = temp.newFolder()
        VoiceModels.unzip(zip("model/am/final.mdl", "model/README"), into)
        assertEquals("model/am/final.mdl", File(into, "am/final.mdl").readText())
    }

    @Test
    fun unzipRefusesToWriteOutside() {
        val into = temp.newFolder()
        assertThrows(IOException::class.java) { VoiceModels.unzip(zip("model/../../out"), into) }
    }
}
