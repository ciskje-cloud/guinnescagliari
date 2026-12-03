package it.prova.guinnesscagliari.data

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Scarica da OpenStreetMap (Overpass API, gratuita e senza chiave) i locali di Cagliari
 * dove si beve birra: pub, biergarten, birrifici, brewpub e ristoranti con birre dichiarate.
 * Bar e caffè restano fuori.
 */
object OverpassApi {

    // Se il primo server è occupato si prova il successivo
    private val ENDPOINTS = listOf(
        "https://overpass-api.de/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter",
        "https://maps.mail.ru/osm/tools/overpass/api/interpreter"
    )

    private val QUERY = """
        [out:json][timeout:60];
        area["name"="Cagliari"]["boundary"="administrative"]["admin_level"="8"]->.a;
        (
          nwr["amenity"~"^(pub|biergarten)$"](area.a);
          nwr["craft"="brewery"](area.a);
          nwr["microbrewery"="yes"](area.a);
          nwr["amenity"~"^(restaurant|fast_food)$"]["brewery"](area.a);
        );
        out center tags;
    """.trimIndent()

    /** Restituisce il JSON grezzo. Va chiamata fuori dal thread principale. */
    fun fetch(): String {
        var lastError: Exception? = null
        for (endpoint in ENDPOINTS) {
            try {
                return post(endpoint)
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw IOException("Nessun server OpenStreetMap raggiungibile", lastError)
    }

    private fun post(endpoint: String): String {
        val conn = URL(endpoint).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 15_000
            conn.readTimeout = 70_000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            conn.setRequestProperty("User-Agent", "GuinnessCagliari/1.0 (app Android di prova)")

            val body = "data=" + URLEncoder.encode(QUERY, "UTF-8")
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                throw IOException("HTTP $code da $endpoint")
            }
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }
}
