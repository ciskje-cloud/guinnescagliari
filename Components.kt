package it.prova.guinnesscagliari.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.prova.guinnesscagliari.data.GuinnessStatus
import it.prova.guinnesscagliari.ui.theme.Amber
import it.prova.guinnesscagliari.ui.theme.Grey
import it.prova.guinnesscagliari.ui.theme.Harp

fun GuinnessStatus.color(): Color = when (this) {
    GuinnessStatus.CONFERMATA -> Harp
    GuinnessStatus.PROBABILE -> Amber
    GuinnessStatus.NON_INDICATA -> Grey
}

/** Etichetta colorata che dice se la Guinness è confermata. */
@Composable
fun StatusBadge(status: GuinnessStatus, modifier: Modifier = Modifier) {
    val c = status.color()
    Row(
        modifier = modifier
            .background(c.copy(alpha = 0.15f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.size(8.dp).background(c, CircleShape))
        Text(
            text = status.label,
            color = c,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun TagChip(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}
