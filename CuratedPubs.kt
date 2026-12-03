package it.prova.guinnesscagliari.data

/**
 * Locali verificati a mano da guide e recensioni (dicembre 2026).
 * Servono a due cose:
 *  1. correggere lo stato Guinness dei locali scaricati da OpenStreetMap (match per nome);
 *  2. comparire comunque in lista se su OSM mancano o se non c'è connessione.
 *
 * [chiave] è un pezzo di nome, minuscolo, usato per riconoscere il locale nei dati OSM.
 */
data class CuratedPub(val chiave: String, val pub: Pub)

object CuratedPubs {

    private fun curated(
        chiave: String, nome: String, tipo: String, zona: String, indirizzo: String,
        telefono: String?, orari: String?, guinness: GuinnessStatus,
        descrizione: String, tag: List<String>
    ) = CuratedPub(
        chiave,
        Pub(
            id = "cur-$chiave", nome = nome, tipo = tipo, zona = zona, indirizzo = indirizzo,
            lat = null, lon = null, telefono = telefono, orari = orari, sito = null,
            guinness = guinness, descrizione = descrizione, birre = emptyList(),
            tag = tag, daOpenStreetMap = false
        )
    )

    val list: List<CuratedPub> = listOf(
        curated(
            "old square", "Old Square Irish Pub", "Pub", "Centro storico",
            "Corso Vittorio Emanuele II 44", "+39070658099", null, GuinnessStatus.CONFERMATA,
            "Irish pub classico con muri del Trecento. Musica dal vivo, calcio sul " +
                "maxischermo e una sala più tranquilla sul retro, la cantina dei Templari.",
            listOf("Irish pub", "Musica live", "Sport in TV")
        ),
        curated(
            "major preep", "Major Preep", "Pub", "Centro storico",
            "Corso Vittorio Emanuele II 307-309", "+393496112734",
            "Mar–Dom 18:30–02:30 · Lun chiuso", GuinnessStatus.CONFERMATA,
            "Risto-pub e cocktail bar: hamburger, Guinness alla spina, concerti e stand-up comedy.",
            listOf("Burger", "Musica live")
        ),
        curated(
            "red fox", "Red Fox Kitchen & Pub", "Pub", "Villanova",
            "Via San Giovanni 400/E", "+393897804129", null, GuinnessStatus.PROBABILE,
            "Pub storico, aperto dal 1981, con cucina curata e sette spine a rotazione. " +
                "La stout è molto lodata.",
            listOf("Dal 1981", "Gastropub")
        ),
        curated(
            "donegal", "Donegal", "Pub", "Centro", "Via Caprera 7", "+39070654777", null,
            GuinnessStatus.PROBABILE,
            "Uno dei pochi Irish pub della città, con arredi e cimeli irlandesi.",
            listOf("Irish pub")
        ),
        curated(
            "cork", "The Cork Irish Pub", "Pub", "Centro", "Via Dante", null, null,
            GuinnessStatus.PROBABILE,
            "Pub accogliente con prezzi onesti; con ogni consumazione arrivano gli stuzzichini.",
            listOf("Irish pub", "Stuzzichini")
        ),
        curated(
            "merlo parlante", "Il Merlo Parlante", "Birreria", "Marina",
            "Via Porto Scalas 69", "+393339774573", "Tutti i giorni 20:00–03:00",
            GuinnessStatus.NON_INDICATA,
            "Birreria storica: circa 200 birre, una cinquantina di panini e tavoli condivisi.",
            listOf("200 birre", "Panini")
        ),
        curated(
            "birrificio di cagliari", "Il Birrificio di Cagliari", "Birrificio", "Is Mirrionis",
            "Via Isaac Newton 24", "+390704560569", null, GuinnessStatus.NON_INDICATA,
            "Birrificio con pub: birre prodotte sul posto, non filtrate, tra cui una stout " +
                "della casa. La Guinness qui non c'è, ma la loro stout merita.",
            listOf("Birre della casa", "Si mangia")
        )
    )
}
