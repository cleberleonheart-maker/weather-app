package com.cleberleonheart.weatherapp.data

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InmetParserTest {

    private fun polygon(vararg rings: List<DoubleArray>): String {
        val coordinates = JSONArray()
        rings.forEach { ring ->
            val ringArray = JSONArray()
            ring.forEach { point ->
                ringArray.put(JSONArray().put(point[0]).put(point[1]))
            }
            coordinates.put(ringArray)
        }
        return JSONObject()
            .put("type", "Polygon")
            .put("coordinates", coordinates)
            .toString()
    }

    private fun baseAlert(): JSONObject = JSONObject()
        .put("id_aviso", 28947)
        .put("id_sequencia", 1)
        .put("descricao", "Tempestade")
        .put("severidade", "Perigo Potencial")
        .put("aviso_cor", "#FFFE00")
        .put("inicio", "2026-12-22 09:00")
        .put("fim", "2026-12-22 23:59")
        .put("riscos", JSONArray().put("Chuva entre 20 e 30 mm/h."))
        .put("instrucoes", JSONArray().put("Não se abrigue debaixo de árvores."))
        .put("estados", "Acre,Mato Grosso")
        .put("municipios", "Rio Branco - AC (1200104),Altamira - PA (1500139)")
        .put("geocodes", "1200104,1500139")
        .put("poligono", polygon(listOf(doubleArrayOf(-60.0, -20.0), doubleArrayOf(-50.0, -20.0), doubleArrayOf(-50.0, -10.0), doubleArrayOf(-60.0, -10.0), doubleArrayOf(-60.0, -20.0))))

    @Test
    fun parseReadsEventSeverityAndWindow() {
        val json = JSONObject()
            .put("hoje", JSONArray().put(baseAlert()))
            .put("futuro", JSONArray())
            .toString()

        val alerts = InmetParser.parse(json)

        assertEquals(1, alerts.size)
        val alert = alerts.first()
        assertEquals(28947L, alert.id)
        assertEquals("Tempestade", alert.event)
        assertEquals(InmetSeverity.PERIGO_POTENCIAL, alert.severity)
        assertEquals("#FFFE00", alert.colorHex)
        assertEquals("2026-12-22 09:00", alert.start)
        assertEquals("2026-12-22 23:59", alert.end)
    }

    @Test
    fun parseReadsCsvStringsAndLists() {
        val json = JSONObject()
            .put("hoje", JSONArray().put(baseAlert()))
            .toString()

        val alert = InmetParser.parse(json).first()

        assertEquals(listOf("Acre", "Mato Grosso"), alert.states)
        assertEquals(listOf("Rio Branco - AC (1200104)", "Altamira - PA (1500139)"), alert.municipalities)
        assertEquals(listOf("Chuva entre 20 e 30 mm/h."), alert.risks)
        assertEquals(listOf("Não se abrigue debaixo de árvores."), alert.instructions)
    }

    @Test
    fun parseDeduplicatesKeepingHighestSequence() {
        val today = baseAlert().put("id_sequencia", 1)
        val future = baseAlert().put("id_sequencia", 2).put("descricao", "Chuvas Intensas")
        val json = JSONObject()
            .put("hoje", JSONArray().put(today))
            .put("futuro", JSONArray().put(future))
            .toString()

        val alerts = InmetParser.parse(json)

        assertEquals(1, alerts.size)
        assertEquals(2, alerts.first().sequence)
        assertEquals("Chuvas Intensas", alerts.first().event)
    }

    @Test
    fun parseSortsBySeverityDescending() {
        val potential = baseAlert().put("id_aviso", 1).put("severidade", "Perigo Potencial")
        val danger = baseAlert().put("id_aviso", 2).put("severidade", "Perigo")
        val json = JSONObject()
            .put("hoje", JSONArray().put(potential).put(danger))
            .toString()

        val alerts = InmetParser.parse(json)

        assertEquals(2, alerts.size)
        assertEquals(InmetSeverity.PERIGO, alerts.first().severity)
        assertEquals(InmetSeverity.PERIGO_POTENCIAL, alerts.last().severity)
    }

    @Test
    fun coversReturnsTrueInsidePolygon() {
        val alert = InmetParser.parse(
            JSONObject()
                .put("hoje", JSONArray().put(baseAlert()))
                .toString()
        ).first()

        assertTrue(alert.covers(-15.0, -55.0))
    }

    @Test
    fun coversReturnsFalseOutsidePolygon() {
        val alert = InmetParser.parse(
            JSONObject()
                .put("hoje", JSONArray().put(baseAlert()))
                .toString()
        ).first()

        assertFalse(alert.covers(-5.0, -55.0))
        assertFalse(alert.covers(-15.0, -40.0))
    }

    @Test
    fun coversReturnsFalseInsideHole() {
        val outer = listOf(
            doubleArrayOf(-60.0, -20.0),
            doubleArrayOf(-50.0, -20.0),
            doubleArrayOf(-50.0, -10.0),
            doubleArrayOf(-60.0, -10.0),
            doubleArrayOf(-60.0, -20.0)
        )
        val hole = listOf(
            doubleArrayOf(-57.0, -17.0),
            doubleArrayOf(-53.0, -17.0),
            doubleArrayOf(-53.0, -13.0),
            doubleArrayOf(-57.0, -13.0),
            doubleArrayOf(-57.0, -17.0)
        )
        val alert = InmetParser.parse(
            JSONObject()
                .put("hoje", JSONArray().put(baseAlert().put("poligono", polygon(outer, hole))))
                .toString()
        ).first()

        assertFalse(alert.covers(-15.0, -55.0))
        assertTrue(alert.covers(-19.0, -58.0))
    }

    @Test
    fun isStormEventMatchesStormKeywords() {
        assertTrue(InmetParser.isStormEvent("Tempestade"))
        assertTrue(InmetParser.isStormEvent("Chuvas Intensas"))
        assertTrue(InmetParser.isStormEvent("Vendaval"))
        assertTrue(InmetParser.isStormEvent("Ciclone Tropical"))
        assertTrue(InmetParser.isStormEvent("Granizo"))
        assertFalse(InmetParser.isStormEvent("Baixa Umidade"))
    }

    @Test
    fun severityFromTextHandlesAllLevels() {
        assertEquals(InmetSeverity.PERIGO_POTENCIAL, InmetSeverity.fromText("Perigo Potencial"))
        assertEquals(InmetSeverity.PERIGO, InmetSeverity.fromText("Perigo"))
        assertEquals(InmetSeverity.GRANDE_PERIGO, InmetSeverity.fromText("Grande Perigo"))
        assertEquals(InmetSeverity.NONE, InmetSeverity.fromText("algo"))
    }
}