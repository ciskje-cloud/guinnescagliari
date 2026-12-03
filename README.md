# Guinness Cagliari 🍺

App Android di prova (Kotlin + Jetpack Compose) con tutti i locali di Cagliari dove si beve birra, scaricati da OpenStreetMap. Chi ha la Guinness è evidenziato in **verde**.

## Cosa fa
- Scarica da internet (OpenStreetMap, gratis, senza chiave) pub, birrerie, birrifici, biergarten e ristoranti con birre dichiarate. **Bar e caffè sono esclusi.**
- Tre stati per la Guinness:
  - 🟢 **Guinness ✓**: indicata su OSM (tag `brewery`) o verificata a mano. Il locale ha bordo e striscia verdi.
  - 🟠 **Irish pub / stout**: probabile, ma non confermata
  - ⚪ **Guinness non indicata**
- Filtri: "Solo Guinness ✓", preferiti, tipo di locale; ricerca per nome, via o zona
- Pulsante ↻ per aggiornare; senza rete mostra gli ultimi dati salvati
- Scheda del locale: birre alla spina, orari, **Portami lì** (Maps), **Chiama**, sito web

## Come avviarla
1. Installa [Android Studio](https://developer.android.com/studio) (gratuito).
2. Estrai lo zip e apri la cartella `GuinnessCagliari` con **File → Open**.
3. Aspetta che Gradle finisca di sincronizzarsi: al primo avvio scarica le librerie e ci mette qualche minuto.
4. Collega il telefono via USB con il **Debug USB** attivo (Impostazioni → Info telefono → tocca 7 volte "Numero build" → Opzioni sviluppatore → Debug USB).
   In alternativa crea un emulatore da **Device Manager**.
5. Premi ▶️ **Run**.

Requisiti: Android 8.0 (API 26) o superiore.

## Come funziona
| Cosa | File |
|---|---|
| Query a OpenStreetMap (cosa scaricare) | `data/OverpassApi.kt` |
| Lettura dei dati e regole per il verde | `data/PubParser.kt` → `classify()` |
| Locali verificati a mano | `data/CuratedPubs.kt` |
| Unione dei dati e copia offline | `data/PubRepository.kt` |
| Lista / Scheda | `ui/PubListScreen.kt`, `ui/PubDetailScreen.kt` |

## Far diventare verde un locale
- **Per tutti:** su [openstreetmap.org](https://www.openstreetmap.org) modifica il locale e aggiungi il tag `brewery=Guinness` (separa più birre con `;`, ad es. `Guinness;Ichnusa`). Al prossimo aggiornamento l'app lo mostra in verde.
- **Solo nell'app:** aggiungi il locale in `CuratedPubs.kt` con `GuinnessStatus.CONFERMATA`.

## Nota sui dati
Dati © OpenStreetMap contributors (licenza ODbL) più verifiche manuali da guide e recensioni (dicembre 2026). Spine e orari cambiano, quindi verifica prima di andare.
