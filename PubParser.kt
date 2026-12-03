package it.prova.guinnesscagliari.data

import org.json.JSONObject

/** Trasforma la risposta di Overpass in una lista di [Pub]. */
object PubParser {

    fun parse(json: String): List<Pub> {
        val elements = JSONObject(json).optJSONArray("elements") ?: return emptyList()
        val result = mutableListOf<Pub>()

        for (i in 0 until elements.length()) {
            val el = elements.getJSONObject(i)
            val t = el.optJSONObject("tags") ?: continue
            val tags = buildMap {
                t.keys().forEach { k -> put(k, t.optString(k)) }
            }

            val nome = tags["name"]?.takeIf { it.isNotBlank() } ?: continue
            if (isBar(tags)) continue

            // I nodi hanno lat/lon, vie e relazioni hanno "center"
            val center = el.optJSONObject("center")
            val lat = if (el.has("lat")) el.optDouble("lat") else center?.optDouble("lat")
            val lon = if (el.has("lon")) el.optDouble("lon") else center?.optDouble("lon")

            val birre = tags["brewery"]
                ?.split(';')
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() && it != "various" && it != "yes" }
                .orEmpty()

            result += Pub(
                id = "osm-${el.optString("type")}-${el.optLong("id")}",
                nome = nome,
                tipo = tipo(tags),
                zona = tags["addr:suburb"] ?: tags["addr:quarter"] ?: tags["addr:neighbourhood"],
                indirizzo = indirizzo(tags),
                lat = lat,
                lon = lon,
                telefono = (tags["phone"] ?: tags["contact:phone"])?.split(';')?.first()?.trim(),
                orari = tags["opening_hours"],
                sito = tags["website"] ?: tags["contact:website"],
                guinness = classify(tags),
                descrizione = tags["description:it"] ?: tags["description"],
                birre = birre,
                tag = extraTags(tags),
                daOpenStreetMap = true
            )
        }
        return result
    }

    /** Bar e caffè vanno esclusi, tranne le tap room dei birrifici. */
    private fun isBar(tags: Map<String, String>): Boolean {
        val amenity = tags["amenity"]
        val isBrewery = tags["craft"] == "brewery" || tags["microbrewery"] == "yes"
        return when (amenity) {
            "cafe", "ice_cream" -> true
            "bar" -> !isBrewery
            else -> false
        }
    }

    private fun classify(tags: Map<String, String>): GuinnessStatus {
        val testo = listOf("brewery", "beer", "drink:beer", "description", "description:it", "note", "name")
            .mapNotNull { tags[it] }
            .joinToString(" ")
            .lowercase()

        val drinkGuinness = tags["drink:guinness"]
        if ("guinness" in testo || drinkGuinness == "yes" || drinkGuinness == "served") {
            return GuinnessStatus.CONFERMATA
        }

        val nome = tags["name"].orEmpty().lowercase()
        val cucina = tags["cuisine"].orEmpty().lowercase()
        if ("irish" in nome || "irland" in nome || "irish" in cucina || "stout" in testo) {
            return GuinnessStatus.PROBABILE
        }
        return GuinnessStatus.NON_INDICATA
    }

    private fun tipo(tags: Map<String, String>): String {
        val nome = tags["name"].orEmpty().lowercase()
        return when {
            tags["craft"] == "brewery" || tags["microbrewery"] == "yes" -> "Birrificio"
            tags["amenity"] == "biergarten" -> "Biergarten"
            tags["amenity"] == "restaurant" -> "Ristorante con birre"
            tags["amenity"] == "fast_food" -> "Paninoteca con birre"
            "birr" in nome -> "Birreria"
            else -> "Pub"
        }
    }

    private fun indirizzo(tags: Map<String, String>): String? {
        val via = tags["addr:street"] ?: return null
        val civico = tags["addr:housenumber"]
        return if (civico.isNullOrBlank()) via else "$via $civico"
    }

    private fun extraTags(tags: Map<String, String>): List<String> = buildList {
        if (tags["outdoor_seating"] == "yes") add("Tavoli all'aperto")
        if (tags["live_music"] == "yes") add("Musica live")
        if (tags["sport"] != null || tags["television"] == "yes") add("Sport in TV")
        if (tags["food"] == "yes") add("Si mangia")
        if (tags["wheelchair"] == "yes") add("Accessibile")
    }
}
