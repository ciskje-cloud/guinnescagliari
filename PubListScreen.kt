@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package it.prova.guinnesscagliari.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import it.prova.guinnesscagliari.data.GuinnessStatus
import it.prova.guinnesscagliari.data.Pub
import it.prova.guinnesscagliari.ui.theme.Gold
import it.prova.guinnesscagliari.ui.theme.Harp
import it.prova.guinnesscagliari.ui.theme.StoutBlack
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PubListScreen(
    pubs: List<Pub>,
    preferiti: Set<String>,
    loading: Boolean,
    errore: String?,
    lastUpdate: Long?,
    onRefresh: () -> Unit,
    onPubClick: (Pub) -> Unit,
    onTogglePreferito: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var soloGuinness by rememberSaveable { mutableStateOf(false) }
    var soloPreferiti by rememberSaveable { mutableStateOf(false) }
    var tipoScelto by rememberSaveable { mutableStateOf<String?>(null) }

    val tipi = pubs.map { it.tipo }.distinct().sorted()
    val conGuinness = pubs.count { it.guinness == GuinnessStatus.CONFERMATA }

    val filtrati = pubs
        .filter { !soloGuinness || it.guinness == GuinnessStatus.CONFERMATA }
        .filter { !soloPreferiti || it.id in preferiti }
        .filter { tipoScelto == null || it.tipo == tipoScelto }
        .filter {
            query.isBlank() ||
                it.nome.contains(query, ignoreCase = true) ||
                it.zona.orEmpty().contains(query, ignoreCase = true) ||
                it.indirizzo.orEmpty().contains(query, ignoreCase = true)
        }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text("Birra a Cagliari", fontWeight = FontWeight.Bold)
                            Text(
                                "${pubs.size} locali · $conGuinness con Guinness",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onRefresh, enabled = !loading) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Aggiorna da internet")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
                if (loading) {
                    LinearProgressIndicator(Modifier.fillMaxWidth(), color = Gold)
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            errore?.let { msg ->
                item {
                    Text(
                        msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Gold.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Cerca per nome, via o zona") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = soloGuinness,
                            onClick = { soloGuinness = !soloGuinness },
                            label = { Text("Solo Guinness ✓") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Harp,
                                selectedLabelColor = StoutBlack
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = soloPreferiti,
                            onClick = { soloPreferiti = !soloPreferiti },
                            label = { Text("Preferiti (${preferiti.size})") }
                        )
                    }
                    items(tipi) { tipo ->
                        FilterChip(
                            selected = tipoScelto == tipo,
                            onClick = { tipoScelto = if (tipoScelto == tipo) null else tipo },
                            label = { Text(tipo) }
                        )
                    }
                }
            }

            if (filtrati.isEmpty() && !loading) {
                item {
                    Text(
                        text = "Nessun locale trovato. Prova a togliere qualche filtro.",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(filtrati, key = { it.id }) { pub ->
                PubCard(
                    pub = pub,
                    isPreferito = pub.id in preferiti,
                    onClick = { onPubClick(pub) },
                    onTogglePreferito = { onTogglePreferito(pub.id) }
                )
            }

            item {
                Spacer(Modifier.height(8.dp))
                val quando = lastUpdate?.let {
                    "Aggiornato il " + SimpleDateFormat("d MMM 'alle' HH:mm", Locale.ITALIAN).format(Date(it))
                } ?: "Dati non ancora scaricati"
                Text(
                    "$quando · Dati © OpenStreetMap contributors (ODbL) + verifiche manuali.\n" +
                        "Le spine cambiano: verifica prima di andare. Bevi responsabilmente.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PubCard(
    pub: Pub,
    isPreferito: Boolean,
    onClick: () -> Unit,
    onTogglePreferito: () -> Unit
) {
    val haGuinness = pub.guinness == GuinnessStatus.CONFERMATA

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (haGuinness) Harp.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surface
        ),
        border = if (haGuinness) BorderStroke(1.5.dp, Harp) else null
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            // Striscia laterale verde per chi ha la Guinness
            Box(
                Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(pub.guinness.color())
            )
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            pub.nome,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        val sotto = listOfNotNull(pub.tipo, pub.zona, pub.indirizzo).joinToString(" · ")
                        Text(
                            sotto,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onTogglePreferito) {
                        Icon(
                            imageVector = if (isPreferito) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = if (isPreferito) "Togli dai preferiti" else "Aggiungi ai preferiti",
                            tint = if (isPreferito) Gold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                StatusBadge(pub.guinness)
                if (pub.tag.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        pub.tag.forEach { TagChip(it) }
                    }
                }
            }
        }
    }
}
