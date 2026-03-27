package sk.mojaciele.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sk.mojaciele.ui.GoalUiModel
import sk.mojaciele.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun GoalCard(goal: GoalUiModel, onClick: () -> Unit) {
    val color = goalColor(goal.colorTag)
    val fmt = NumberFormat.getInstance(Locale("sk"))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Left color bar
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(color)
            )

            Column(modifier = Modifier.padding(20.dp).weight(1f)) {
                Text(
                    text = goal.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDim,
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = goal.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                )

                Spacer(Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = fmt.format(goal.remaining),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary,
                        letterSpacing = (-1).sp,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${goal.unit} zostáva",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextDim,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Progress bar
                LinearProgressIndicator(
                    progress = { goal.percent / 100f },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = color,
                    trackColor = Surface2,
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${goal.percent}% splnené",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextDim,
                    )
                    Text(
                        text = formatDaily(goal) + " / deň",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextDim,
                    )
                }
            }
        }
    }
}

fun formatDaily(goal: GoalUiModel): String {
    val fmt = NumberFormat.getInstance(Locale("sk"))
    return when (goal.id) {
        "kcal" -> fmt.format(goal.dailyNeeded.toInt())
        "kockaci" -> "${fmt.format(goal.dailyNeeded.toInt())}€"
        else -> String.format(Locale("sk"), "%.1f", goal.dailyNeeded)
    }
}
