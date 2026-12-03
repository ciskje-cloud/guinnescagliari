package it.prova.guinnesscagliari.data

/** Quanto siamo sicuri che il locale serva Guinness. L'ordine conta: prima i più sicuri. */
enum class GuinnessStatus(val label: String, val spiegazione: String) {
    CONFERMATA(
        label = "Guinness ✓",
        spiegazione = "La Guinness è indicata su OpenStreetMap o confermata dalle recensioni."
    ),
    PROBABILE(
        label = "Irish pub / stout",
        spiegazione = "È un Irish pub o ha una stout alla spina: la Guinness è probabile, ma non confermata."
    ),
    NON_INDICATA(
        label = "Guinness non indicata",
        spiegazione = "Qui si beve birra, ma nessuno ha ancora segnalato la Guinness. Chiama per chiedere!"
    )
}

data class Pub(
    val id: String,
    val nome: String,
    val tipo: String,              // Pub, Birreria, Birrificio, Biergarten...
    val zona: String?,
    val indirizzo: String?,
    val lat: Double?,
    val lon: Double?,
    val telefono: String?,
    val orari: String?,
    val sito: String?,
    val guinness: GuinnessStatus,
    val descrizione: String?,
    val birre: List<String>,       // birre dichiarate su OSM (tag "brewery")
    val tag: List<String>,
    val daOpenStreetMap: Boolean
)
