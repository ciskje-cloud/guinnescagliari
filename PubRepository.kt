package it.prova.guinnesscagliari.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Unisce i dati scaricati da OpenStreetMap con i locali verificati a mano
 * e tiene una copia sul telefono per quando non c'è connessione.
 */
class PubRepository(context: Context) {

    private val cacheFile = File(context.filesDir, "overpass_cache.json")

    /** Ora dell'ultimo download riuscito (millisecondi), o null se mai scaricato. */
    fun lastUpdate(): Long? = cacheFile.takeIf { it.exists() }?.lastModified()

    /** Lista disponibile subito, senza rete: copia salvata se c'è, altrimenti solo i locali verificati. */
    fun loadOffline(): List<Pub> {
        val json = runCatching { cacheFile.takeIf { it.exists() }?.readText() }.getOrNull()
        val osm = json?.let { runCatching { PubParser.parse(it) }.getOrNull() }.orEmpty()
        return merge(osm)
    }

    /** Scarica i dati aggiornati. Lancia un'eccezione se la rete non va. */
    suspend fun refresh(): List<Pub> = withContext(Dispatchers.IO) {
        val json = OverpassApi.fetch()
        val osm = PubParser.parse(json)        // se il JSON è rotto, non sovrascriviamo la cache
        cacheFile.writeText(json)
        merge(osm)
    }

    fun byId(pubs: List<Pub>, id: String): Pub? = pubs.firstOrNull { it.id == id }

    private fun merge(osm: List<Pub>): List<Pub> {
        val usati = mutableSetOf<String>()

        val arricchiti = osm.map { p ->
            val c = CuratedPubs.list.firstOrNull { it.chiave in p.nome.lowercase() }
                ?: return@map p
            usati += c.chiave
            p.copy(
                // vince lo stato più sicuro tra OSM e verifica manuale
                guinness = minOf(p.guinness, c.pub.guinness),
                descrizione = p.descrizione ?: c.pub.descrizione,
                indirizzo = p.indirizzo ?: c.pub.indirizzo,
                zona = p.zona ?: c.pub.zona,
                telefono = p.telefono ?: c.pub.telefono,
                orari = p.orari ?: c.pub.orari,
                tag = (p.tag + c.pub.tag).distinct()
            )
        }

        val mancanti = CuratedPubs.list.filter { it.chiave !in usati }.map { it.pub }

        return (arricchiti + mancanti)
            .distinctBy { it.nome.lowercase().trim() }
            .sortedWith(compareBy<Pub>({ it.guinness.ordinal }, { it.nome.lowercase() }))
    }
}
