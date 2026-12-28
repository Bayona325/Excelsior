package com.excelsior.escritura.data.remote

import com.excelsior.escritura.data.local.AreaEntity
import com.excelsior.escritura.domain.model.ProjectType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URISyntaxException
import java.net.URL

data class ClassificationBlock(
    val id: String,
    val sourceFragmentId: Long,
    val sourcePage: Int?,
    val segmentOrder: Int,
    val text: String
)

data class ClassificationAssignment(val blockId: String, val areaId: Long?, val confidence: Double)

data class RecommendationDraft(val areaId: Long?, val whatMissing: String, val why: String)

class AiClassificationClient {
    suspend fun classify(
        endpoint: String,
        projectType: ProjectType,
        blocks: List<ClassificationBlock>,
        areas: List<AreaEntity>
    ): List<ClassificationAssignment> = withContext(Dispatchers.IO) {
        validateEndpoint(endpoint)
        val request = JSONObject()
            .put("projectType", projectType.name)
            .put("blocks", JSONArray().apply {
                blocks.forEach { block ->
                    put(
                        JSONObject()
                            .put("id", block.id)
                            .put("sourcePage", block.sourcePage ?: JSONObject.NULL)
                            .put("text", block.text)
                    )
                }
            })
            .put("areas", JSONArray().apply {
                areas.forEach { area ->
                    put(JSONObject().put("id", area.id).put("name", area.name))
                }
            })

        val response = postJson(resolveEndpoint(endpoint, "v1/classify"), request)
        validateResponse(response, blocks, areas)
    }

    suspend fun recommend(
        endpoint: String,
        projectType: ProjectType,
        blocks: List<ClassificationBlock>,
        areas: List<AreaEntity>
    ): List<RecommendationDraft> = withContext(Dispatchers.IO) {
        validateEndpoint(endpoint)
        val request = JSONObject()
            .put("projectType", projectType.name)
            .put("blocks", JSONArray().apply {
                blocks.forEach { block ->
                    put(
                        JSONObject()
                            .put("id", block.id)
                            .put("sourcePage", block.sourcePage ?: JSONObject.NULL)
                            .put("text", block.text)
                    )
                }
            })
            .put("areas", JSONArray().apply {
                areas.forEach { area -> put(JSONObject().put("id", area.id).put("name", area.name)) }
            })
        val response = postJson(resolveEndpoint(endpoint, "v1/recommendations"), request)
        validateRecommendations(response, areas)
    }

    private fun postJson(endpoint: String, request: JSONObject): JSONObject {
        val connection = URL(endpoint).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = CONNECT_TIMEOUT_MILLIS
            connection.readTimeout = READ_TIMEOUT_MILLIS
            connection.instanceFollowRedirects = false
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("Cache-Control", "no-store")
            connection.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(request.toString()) }

            val statusCode = connection.responseCode
            if (statusCode !in 200..299) {
                throw IOException("El backend respondió con HTTP $statusCode.")
            }
            val responseBytes = connection.inputStream.use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    if (output.size() + read > MAX_RESPONSE_BYTES) {
                        throw IOException("La respuesta del backend supera el tamaño permitido.")
                    }
                    output.write(buffer, 0, read)
                }
                output.toByteArray()
            }
            return JSONObject(responseBytes.toString(Charsets.UTF_8))
        } finally {
            connection.disconnect()
        }
    }

    private fun resolveEndpoint(baseUrl: String, route: String): String {
        val normalized = if (baseUrl.endsWith('/')) baseUrl else "$baseUrl/"
        return URI(normalized).resolve(route).toString()
    }

    private fun validateEndpoint(value: String) {
        val uri = try {
            URI(value)
        } catch (error: URISyntaxException) {
            throw IllegalArgumentException("La URL del backend no tiene un formato válido.", error)
        }
        require(uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()) {
            "La URL del backend debe usar HTTPS."
        }
        require(uri.userInfo == null && uri.rawQuery == null) {
            "No incluyas credenciales ni parámetros secretos en la URL del backend."
        }
    }

    private fun validateResponse(
        response: JSONObject,
        blocks: List<ClassificationBlock>,
        areas: List<AreaEntity>
    ): List<ClassificationAssignment> {
        require(response.keys().asSequence().toSet() == setOf("assignments")) {
            "La respuesta del backend no cumple el formato JSON esperado."
        }
        val knownBlocks = blocks.associateBy { it.id }
        val knownAreaIds = areas.map { it.id }.toSet()
        val seen = mutableSetOf<String>()
        val assignments = response.getJSONArray("assignments")
        require(assignments.length() == blocks.size) {
            "El backend no devolvió una clasificación para cada fragmento."
        }
        return (0 until assignments.length()).map { index ->
            val item = assignments.getJSONObject(index)
            require(item.keys().asSequence().toSet() == setOf("blockId", "areaId", "confidence")) {
                "La respuesta del backend contiene campos inesperados."
            }
            val blockId = item.getString("blockId")
            require(blockId in knownBlocks && seen.add(blockId)) {
                "El backend devolvió un identificador de fragmento desconocido o repetido."
            }
            val rawAreaId = item.get("areaId")
            val areaId = when (rawAreaId) {
                JSONObject.NULL -> null
                is Number -> rawAreaId.toLong().also {
                    require(rawAreaId.toDouble() == it.toDouble() && it in knownAreaIds) {
                        "El backend asignó un área que no pertenece al proyecto."
                    }
                }
                else -> throw IllegalArgumentException("El identificador del área no es válido.")
            }
            val confidenceValue = item.get("confidence")
            require(confidenceValue is Number) { "La confianza de la respuesta no es numérica." }
            val confidence = confidenceValue.toDouble()
            require(confidence.isFinite() && confidence in 0.0..1.0) {
                "La confianza debe estar entre cero y uno."
            }
            ClassificationAssignment(
                blockId = blockId,
                areaId = if (confidence >= MIN_CONFIDENCE) areaId else null,
                confidence = confidence
            )
        }
    }

    private fun validateRecommendations(
        response: JSONObject,
        areas: List<AreaEntity>
    ): List<RecommendationDraft> {
        require(response.keys().asSequence().toSet() == setOf("recommendations")) {
            "La respuesta del backend no cumple el formato JSON esperado."
        }
        val areaIds = areas.map { it.id }.toSet()
        val items = response.getJSONArray("recommendations")
        require(items.length() <= MAX_RECOMMENDATIONS) {
            "El backend devolvió demasiadas recomendaciones."
        }
        return (0 until items.length()).map { index ->
            val item = items.getJSONObject(index)
            require(item.keys().asSequence().toSet() == setOf("areaId", "whatMissing", "why")) {
                "La respuesta del backend contiene campos inesperados."
            }
            val rawAreaId = item.get("areaId")
            val areaId = when (rawAreaId) {
                JSONObject.NULL -> null
                is Number -> rawAreaId.toLong().also {
                    require(rawAreaId.toDouble() == it.toDouble() && it in areaIds) {
                        "El backend asignó una recomendación a un área desconocida."
                    }
                }
                else -> throw IllegalArgumentException("El identificador del área no es válido.")
            }
            val missing = item.getString("whatMissing").trim()
            val why = item.getString("why").trim()
            require(missing.isNotEmpty() && missing.length <= MAX_MISSING_LENGTH) {
                "La recomendación tiene un campo 'whatMissing' no válido."
            }
            require(why.isNotEmpty() && why.length <= MAX_WHY_LENGTH) {
                "La recomendación tiene un campo 'why' no válido."
            }
            RecommendationDraft(areaId, missing, why)
        }
    }

    companion object {
        private const val CONNECT_TIMEOUT_MILLIS = 15_000
        private const val READ_TIMEOUT_MILLIS = 60_000
        private const val MAX_RESPONSE_BYTES = 2 * 1024 * 1024
        private const val MAX_RECOMMENDATIONS = 50
        private const val MAX_MISSING_LENGTH = 300
        private const val MAX_WHY_LENGTH = 600
        private const val MIN_CONFIDENCE = 0.65
    }
}
