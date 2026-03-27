package sk.mojaciele.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import sk.mojaciele.ui.theme.*

@Composable
fun CountdownHeader(daysRemaining: Int, totalDays: Int) {
    val elapsed = totalDays - daysRemaining
    val progress = (elapsed.toFloat() / totalDays).coerceIn(0f, 1f)

    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
        Text(
            text = "Moje Ciele",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$daysRemaining dní zostáva",
                style = MaterialTheme.typography.bodyMedium,
                color = TextDim,
            )
            Spacer(Modifier.width(12.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.weight(1f).height(4.dp),
                color = AccentWork,
                trackColor = Surface2,
            )
        }
    }
}
