package com.cleberleonheart.weatherapp.data

import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer

object InmetParser {

    private val stormKeywords = listOf(
        "tempestade",
        "temporal",
        "chuva",
        "vendaval",
        "vento",
        "granizo",
        "ciclone",
        "furacao",
        "tornado",
        "rajada"
    )

    fun parse(json: String): List<InmetAlert> {
        val root = JSONObject(json)
        val merged = LinkedHashMap<Long, InmetAlert>()
        for (block in listOf("hoje", "futuro")) {
            val array = root.optJSONArray(block) ?: continue
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val alert = parseAlert(item) ?: continue
                val existing = merged[alert.id]
                if (existing == null || alert.sequence >= existing.sequence) {
                    merged[alert.id] = alert
                }
            }
        }
        return merged.values.sortedWith(
            compareByDescending<InmetAlert> { it.severity.rank }.thenBy { it.start }
        )
    }

    fun isStormEvent(event: String): Boolean {
        val normalized = normalize(event)
        return stormKeywords.any { normalized.contains(it) }
    }

    private fun parseAlert(item: JSONObject): InmetAlert? {
        val id = item.optLong("id_aviso", item.optLong("id"))
        if (id == 0L) return null
        val event = item.optString("descricao").trim()
        val start = item.optString("inicio").trim().ifBlank {
            combineDateTime(item.optString("data_inicio"), item.optString("hora_inicio"))
        }
        val end = item.optString("fim").trim().ifBlank {
            combineDateTime(item.optString("data_fim"), item.optString("hora_fim"))
        }
        return InmetAlert(
            id = id,
            sequence = item.optInt("id_sequencia", 1),
            event = event,
            severity = InmetSeverity.fromText(item.optString("severidade")),
            colorHex = item.optString("aviso_cor").trim(),
            start = start,
            end = end,
            risks = stringList(item.opt("riscos")),
            instructions = stringList(item.opt("instrucoes")),
            states = stringList(item.opt("estados")),
            municipalities = stringList(item.opt("municipios")),
            rings = parsePolygons(item.opt("poligono"))
        )
    }

    private fun combineDateTime(date: String, time: String): String {
        val day = date.trim().take(10)
        val hour = time.trim()
        return when {
            day.isBlank() && hour.isBlank() -> ""
            day.isBlank() -> hour
            hour.isBlank() -> day
            else -> "$day $hour"
        }
    }

    private fun stringList(raw: Any?): List<String> = when (raw) {
        is JSONArray -> buildList {
            for (index in 0 until raw.length()) {
                val text = raw.optString(index).trim()
                if (text.isNotBlank()) add(text)
            }
        }
        is String -> buildList {
            for (text in raw.split(",")) {
                val trimmed = text.trim()
                if (trimmed.isNotBlank()) add(trimmed)
            }
        }
        else -> emptyList()
    }

    private fun parsePolygons(raw: Any?): List<InmetRing> {
        val obj = when (raw) {
            is JSONObject -> raw
            is String -> raw.trim().takeIf { it.isNotEmpty() }
                ?.let { runCatching { JSONObject(it) }.getOrNull() }
            else -> null
        } ?: return emptyList()
        val coordinates = obj.optJSONArray("coordinates") ?: return emptyList()
        val rings = mutableListOf<InmetRing>()
        when (obj.optString("type")) {
            "Polygon" -> {
                for (ringIndex in 0 until coordinates.length()) {
                    addRing(rings, coordinates.optJSONArray(ringIndex), ringIndex > 0)
                }
            }
            "MultiPolygon" -> {
                for (polygonIndex in 0 until coordinates.length()) {
                    val polygon = coordinates.optJSONArray(polygonIndex) ?: continue
                    for (ringIndex in 0 until polygon.length()) {
                        addRing(rings, polygon.optJSONArray(ringIndex), ringIndex > 0)
                    }
                }
            }
        }
        return rings
    }

    private fun addRing(target: MutableList<InmetRing>, ring: JSONArray?, isHole: Boolean) {
        if (ring == null || ring.length() < 3) return
        val points = ArrayList<DoubleArray>(ring.length())
        for (vertexIndex in 0 until ring.length()) {
            val vertex = ring.optJSONArray(vertexIndex) ?: continue
            if (vertex.length() < 2) continue
            points.add(doubleArrayOf(vertex.optDouble(0), vertex.optDouble(1)))
        }
        if (points.size >= 3) {
            target.add(InmetRing(points, isHole))
        }
    }

    private fun normalize(text: String): String = Normalizer
        .normalize(text.lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
}