package com.ajinkya.ift3dmodelandroidapp

import com.ajinkya.ift3dmodelandroidapp.model.GlbParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

class GlbParserTest {

    @Test
    fun testParseSyntheticGlb() {
        val jsonText = """
            {
                "nodes": [
                    {
                        "name": "Piston",
                        "translation": [0.2, 1.4, 0.0],
                        "extras": { "prop": "Piston head" }
                    },
                    {
                        "name": "Cylinder",
                        "translation": [0.0, 0.0, 0.0]
                    }
                ]
            }
        """.trimIndent()

        val jsonBytes = jsonText.toByteArray(Charsets.UTF_8)
        val jsonChunkLen = jsonBytes.size

        val os = ByteArrayOutputStream()
        val headerBb = ByteBuffer.allocate(12).order(ByteOrder.LITTLE_ENDIAN)
        headerBb.putInt(0x46546C67) // "glTF"
        headerBb.putInt(2)          // version
        headerBb.putInt(12 + 8 + jsonChunkLen)
        os.write(headerBb.array())

        val chunkBb = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN)
        chunkBb.putInt(jsonChunkLen)
        chunkBb.putInt(0x4E4F534A) // "JSON"
        os.write(chunkBb.array())

        os.write(jsonBytes)

        val labels = GlbParser.parseLabels(os.toByteArray().inputStream())
        assertEquals(1, labels.size)
        assertEquals("Piston", labels[0].nodeName)
        assertEquals("Piston head", labels[0].labelText)
        assertEquals(0.2f, labels[0].positionX, 0.001f)
        assertEquals(1.4f, labels[0].positionY, 0.001f)
        assertEquals(0.0f, labels[0].positionZ, 0.001f)
    }

    @Test
    fun testParseBundledGlbFiles() {
        val assetsDir = File("src/main/assets/models")
        if (assetsDir.exists()) {
            val glbFiles = assetsDir.listFiles { _, name -> name.endsWith(".glb") }
            assertNotNull(glbFiles)
            for (file in glbFiles!!) {
                FileInputStream(file).use { stream ->
                    val labels = GlbParser.parseLabels(stream)
                    println("File: ${file.name}, Labeled parts count: ${labels.size}")
                }
            }
        }
    }
}
