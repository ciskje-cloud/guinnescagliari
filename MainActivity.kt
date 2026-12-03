package it.prova.guinnesscagliari

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import it.prova.guinnesscagliari.data.FavoritesStore
import it.prova.guinnesscagliari.data.PubRepository
import it.prova.guinnesscagliari.ui.PubDetailScreen
import it.prova.guinnesscagliari.ui.PubListScreen
import it.prova.guinnesscagliari.ui.theme.GuinnessTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GuinnessTheme {
                GuinnessApp()
            }
        }
    }
}

@Composable
fun GuinnessApp() {
    val context = LocalContext.current
    val store = remember { FavoritesStore(context) }
    val repo = remember { PubRepository(context) }
    val scope = rememberCoroutineScope()

    // Si parte subito con i dati salvati, poi si aggiorna da internet
    var pubs by remember { mutableStateOf(repo.loadOffline()) }
    var lastUpdate by remember { mutableStateOf(repo.lastUpdate()) }
    var loading by remember { mutableStateOf(false) }
    var errore by remember { mutableStateOf<String?>(null) }
    var giaScaricato by rememberSaveable { mutableStateOf(false) }

    var preferiti by remember { mutableStateOf(store.load()) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }

    fun aggiorna() {
        if (loading) return
        scope.launch {
            loading = true
            errore = null
            try {
                pubs = repo.refresh()
                lastUpdate = repo.lastUpdate()
                giaScaricato = true
            } catch (e: Exception) {
                errore = "Aggiornamento non riuscito: controlla la connessione. " +
                    "Intanto vedi gli ultimi dati salvati."
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!giaScaricato) aggiorna()
    }

    val togglePreferito: (String) -> Unit = { id ->
        preferiti = if (id in preferiti) preferiti - id else preferiti + id
        store.save(preferiti)
    }

    val selected = selectedId?.let { repo.byId(pubs, it) }

    if (selected == null) {
        PubListScreen(
            pubs = pubs,
            preferiti = preferiti,
            loading = loading,
            errore = errore,
            lastUpdate = lastUpdate,
            onRefresh = { aggiorna() },
            onPubClick = { selectedId = it.id },
            onTogglePreferito = togglePreferito
        )
    } else {
        BackHandler { selectedId = null }
        PubDetailScreen(
            pub = selected,
            isPreferito = selected.id in preferiti,
            onBack = { selectedId = null },
            onTogglePreferito = { togglePreferito(selected.id) }
        )
    }
}
