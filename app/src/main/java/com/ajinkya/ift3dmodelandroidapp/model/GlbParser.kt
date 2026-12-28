package com.ajinkya.ift3dmodelandroidapp.model

import android.content.Context
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

object GlbParser {

    private const val GLTF_MAGIC = 0x46546C67 // "glTF"
    private const val CHUNK_TYPE_JSON = 0x4E4F534A // "JSON"
    private val PROP_REGEX = "\"prop\"\\s*:\\s*\"((?:\\\\\"|[^\"])*)\"".toRegex()
    private val NAME_REGEX = "\"name\"\\s*:\\s*\"((?:\\\\\"|[^\"])*)\"".toRegex()

    fun parseLabelsFromAsset(context: Context, assetPath: String): List<PartLabel> {
        return try {
            context.assets.open(assetPath).use { inputStream ->
                parseLabels(inputStream)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun parseLabels(inputStream: InputStream): List<PartLabel> {
        val labels = mutableListOf<PartLabel>()
        try {
            val headerBuffer = ByteArray(12)
            if (!readFully(inputStream, headerBuffer)) return emptyList()

            val headerBb = ByteBuffer.wrap(headerBuffer).order(ByteOrder.LITTLE_ENDIAN)
            val magic = headerBb.int
            if (magic != GLTF_MAGIC) return emptyList()

            headerBb.int // version
            headerBb.int // totalLength

            val chunkHeaderBuffer = ByteArray(8)
            if (!readFully(inputStream, chunkHeaderBuffer)) return emptyList()

            val chunkHeaderBb = ByteBuffer.wrap(chunkHeaderBuffer).order(ByteOrder.LITTLE_ENDIAN)
            val chunkLength = chunkHeaderBb.int
            val chunkType = chunkHeaderBb.int

            if (chunkType != CHUNK_TYPE_JSON || chunkLength <= 0) return emptyList()

            val jsonBytes = ByteArray(chunkLength)
            if (!readFully(inputStream, jsonBytes)) return emptyList()

            val jsonString = String(jsonBytes, Charsets.UTF_8)
            labels.addAll(extractLabelsFromJson(jsonString))

        } catch (e: Exception) {
            e.printStackTrace()
        }
        return labels
    }

    internal fun extractLabelsFromJson(jsonString: String): List<PartLabel> {
        val labels = mutableListOf<PartLabel>()
        try {
            // Locate "nodes" array in JSON string
            val nodesIndex = jsonString.indexOf("\"nodes\"")
            if (nodesIndex == -1) return emptyList()

            val arrayStart = jsonString.indexOf('[', nodesIndex)
            if (arrayStart == -1) return emptyList()

            val arrayEnd = findMatchingBracket(jsonString, arrayStart)
            if (arrayEnd == -1) return emptyList()

            val nodesSub = jsonString.substring(arrayStart + 1, arrayEnd)
            val nodeBlocks = splitJsonObjects(nodesSub)

            for ((nodeIndex, block) in nodeBlocks.withIndex()) {
                if (!block.contains("\"extras\"") || !block.contains("\"prop\"")) continue

                val propVal = extractStringValue(block, PROP_REGEX) ?: continue
                if (propVal.isEmpty()) continue

                val nameVal = extractStringValue(block, NAME_REGEX) ?: "Node_$nodeIndex"
                val (posX, posY, posZ) = extractTranslation(block)

                labels.add(
                    PartLabel(
                        nodeIndex = nodeIndex,
                        nodeName = nameVal,
                        labelText = propVal,
                        positionX = posX,
                        positionY = posY,
                        positionZ = posZ
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return labels
    }

    private fun findMatchingBracket(str: String, start: Int): Int {
        var depth = 0
        var inQuotes = false
        var isEscaped = false
        for (i in start until str.length) {
            val c = str[i]
            if (isEscaped) {
                isEscaped = false
                continue
            }
            if (c == '\\') {
                isEscaped = true
                continue
            }
            if (c == '"') {
                inQuotes = !inQuotes
                continue
            }
            if (!inQuotes) {
                if (c == '[' || c == '{') depth++
                else if (c == ']' || c == '}') {
                    depth--
                    if (depth == 0) return i
                }
            }
        }
        return -1
    }

    private fun splitJsonObjects(arrayContent: String): List<String> {
        val objects = mutableListOf<String>()
        var depth = 0
        var start = -1
        var inQuotes = false
        var isEscaped = false

        for (i in arrayContent.indices) {
            val c = arrayContent[i]
            if (isEscaped) {
                isEscaped = false
                continue
            }
            if (c == '\\') {
                isEscaped = true
                continue
            }
            if (c == '"') {
                inQuotes = !inQuotes
                continue
            }
            if (!inQuotes) {
                if (c == '{') {
                    if (depth == 0) start = i
                    depth++
                } else if (c == '}') {
                    depth--
                    if (depth == 0 && start != -1) {
                        objects.add(arrayContent.substring(start, i + 1))
                        start = -1
                    }
                }
            }
        }
        return objects
    }

    private fun readFully(inputStream: InputStream, buffer: ByteArray): Boolean {
        var bytesRead = 0
        while (bytesRead < buffer.size) {
            val read = inputStream.read(buffer, bytesRead, buffer.size - bytesRead)
            if (read == -1) return false
            bytesRead += read
        }
        return true
    }

    private fun extractStringValue(jsonBlock: String, pattern: Regex): String? {
        val match = pattern.find(jsonBlock) ?: return null
        return match.groupValues[1].replace("\\\"", "\"")
    }

    private fun extractTranslation(jsonBlock: String): Triple<Float, Float, Float> {
        val transIndex = jsonBlock.indexOf("\"translation\"")
        if (transIndex == -1) return Triple(0f, 0f, 0f)

        val startBracket = jsonBlock.indexOf('[', transIndex)
        if (startBracket == -1) return Triple(0f, 0f, 0f)

        val endBracket = jsonBlock.indexOf(']', startBracket)
        if (endBracket == -1) return Triple(0f, 0f, 0f)

        val content = jsonBlock.substring(startBracket + 1, endBracket)
        val tokens = content.split(",").map { it.trim().toFloatOrNull() ?: 0f }
        return Triple(
            tokens.getOrElse(0) { 0f },
            tokens.getOrElse(1) { 0f },
            tokens.getOrElse(2) { 0f }
        )
    }
}
