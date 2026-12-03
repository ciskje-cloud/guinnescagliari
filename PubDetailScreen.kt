@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package it.prova.guinnesscagliari.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.prova.guinnesscagliari.data.GuinnessStatus
import it.prova.guinnesscagliari.data.Pub
import it.prova.guinnesscagliari.ui.theme.Gold
import it.prova.guinnesscagliari.ui.theme.Harp

@Composable
fun PubDetailScreen(
    pub: Pub,
    isPreferito: Boolean,
    onBack: () -> Unit,
    onTogglePreferito: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(pub.nome) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Indietro")
                    }
                },
                actions = {
                    IconButton(onClick = onTogglePreferito) {
                        Icon(
                            imageVector = if (isPreferito) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = "Preferito",
                            tint = if (isPreferito) Gold else MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                pub.tipo,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))

            // Riquadro Guinness: verde se c'è
            val haGuinness = pub.guinness == GuinnessStatus.CONFERMATA
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = pub.guinness.color().copy(alpha = 0.12f)
                ),
                border = if (haGuinness) BorderStroke(1.5.dp, Harp) else null
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    StatusBadge(pub.guinness)
                    Spacer(Modifier.height(6.dp))
                    Text(pub.guinness.spiegazione, style = MaterialTheme.typography.bodySmall)
                }
            }

            pub.descrizione?.let {
                Spacer(Modifier.height(20.dp))
                Text(it, style = MaterialTheme.typography.bodyLarge)
            }

            if (pub.tag.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    pub.tag.forEach { TagChip(it) }
                }
            }

            Spacer(Modifier.height(20.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val luogo = listOfNotNull(pub.indirizzo, pub.zona).joinToString(" · ")
                    InfoRow(Icons.Filled.Place, luogo.ifBlank { "Indirizzo non indicato" } + ", Cagliari")
                    InfoRow(Icons.Filled.Schedule, pub.orari ?: "Orari non disponibili")
                    pub.telefono?.let { InfoRow(Icons.Filled.Call, it) }
                    if (pub.birre.isNotEmpty()) {
                        InfoRow(Icons.Filled.LocalDrink, "Alla spina: " + pub.birre.joinToString(", "))
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { openInMaps(context, pub) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.Directions, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Portami lì", fontWeight = FontWeight.Bold)
            }

            pub.telefono?.let { tel ->
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { dial(context, tel) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (haGuinness) "Chiama" else "Chiama per chiedere della Guinness")
                }
            }

            pub.sito?.let { url ->
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { openUrl(context, url) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Language, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sito web")
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(
                if (pub.daOpenStreetMap) "Fonte: © OpenStreetMap contributors"
                else "Fonte: verifica manuale da guide e recensioni",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Apre Maps: con le coordinate se le abbiamo, altrimenti cercando nome e indirizzo. */
private fun openInMaps(context: Context, pub: Pub) {
    val label = Uri.encode(pub.nome)
    val search = Uri.encode(listOfNotNull(pub.nome, pub.indirizzo, "Cagliari").joinToString(", "))
    val geo = if (pub.lat != null && pub.lon != null) {
        "geo:${pub.lat},${pub.lon}?q=${pub.lat},${pub.lon}($label)"
    } else {
        "geo:0,0?q=$search"
    }
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(geo)))
    } catch (e: ActivityNotFoundException) {
        openUrl(context, "https://www.google.com/maps/search/?api=1&query=$search")
    }
}

private fun openUrl(context: Context, url: String) {
    val full = if (url.startsWith("http")) url else "https://$url"
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(full)))
    } catch (_: ActivityNotFoundException) {
    }
}

/** Apre il tastierino con il numero già composto (non serve alcun permesso). */
private fun dial(context: Context, tel: String) {
    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${tel.replace(" ", "")}")))
}
