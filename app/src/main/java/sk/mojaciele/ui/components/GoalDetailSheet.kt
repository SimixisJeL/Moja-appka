package sk.mojaciele.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sk.mojaciele.data.LogEntry
import sk.mojaciele.ui.GoalUiModel
import sk.mojaciele.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalDetailSheet(
    goal: GoalUiModel,
    logs: List<LogEntry>,
    onBack: () -> Unit,
    onIncrement: (String) -> Unit,
    onAddAmount: (String, Double) -> Unit,
    onDeleteLog: (Long, String, Double) -> Unit,
) {
    val fmt = NumberFormat.getInstance(Locale("sk"))
    val color = goalColor(goal.colorTag)
    val animatedProgress by animateFloatAsState(goal.percent / 100f, label = "progress")

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        TopAppBar(
            title = { Text(goal.name, style = MaterialTheme.typography.titleLarge, maxLines = 2) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Späť")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Background),
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Big remaining number
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = fmt.format(goal.remaining),
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary,
                        letterSpacing = (-3).sp,
                    )
                    Text(goal.unit, style = MaterialTheme.typography.bodyLarge, color = TextDim)
                    Text(
                        "ZOSTÁVA",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextDim,
                        letterSpacing = 2.sp,
                    )
                }
            }

            // Ring chart
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(160.dp)) {
                        val strokeWidth = 12.dp.toPx()
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

                        drawArc(
                            color = Surface2,
                            startAngle = 0f, sweepAngle = 360f, useCenter = false,
                            topLeft = topLeft, size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )
                        drawArc(
                            color = color,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = topLeft, size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )
                    }
                    Text(
                        "${goal.percent}%",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                    )
                }
            }

            // Stats row
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("splnené", fmt.format(goal.current), Modifier.weight(1f))
                    StatCard("cieľ", fmt.format(goal.target), Modifier.weight(1f))
                    StatCard("denne treba", formatDaily(goal), Modifier.weight(1f))
                }
            }

            // Action section
            item {
                if (goal.inputType == "increment") {
                    IncrementSection(goal, onIncrement)
                } else {
                    LogInputSection(goal, onAddAmount)
                }
            }

            // History
            if (logs.isNotEmpty()) {
                item {
                    Text(
                        "História",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDim,
                    )
                }
                items(logs, key = { it.id }) { entry ->
                    LogEntryRow(entry, goal, onDeleteLog)
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
    ) {
        Column(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextDim)
        }
    }
}

@Composable
private fun IncrementSection(goal: GoalUiModel, onIncrement: (String) -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Pridať progres", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { onIncrement(goal.id) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Surface2),
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("+1 ${goal.unitSingular}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LogInputSection(goal: GoalUiModel, onAddAmount: (String, Double) -> Unit) {
    var inputText by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Pridať progres", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("0", textAlign = TextAlign.Center) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = {
                        val amount = inputText.toDoubleOrNull()
                        if (amount != null && amount > 0) {
                            onAddAmount(goal.id, amount)
                            inputText = ""
                            focusManager.clearFocus()
                        }
                    }),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
                Text(goal.unit, color = TextDim)
                FilledIconButton(
                    onClick = {
                        val amount = inputText.toDoubleOrNull()
                        if (amount != null && amount > 0) {
                            onAddAmount(goal.id, amount)
                            inputText = ""
                            focusManager.clearFocus()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Pridať")
                }
            }
        }
    }
}

@Composable
private fun LogEntryRow(
    entry: LogEntry,
    goal: GoalUiModel,
    onDelete: (Long, String, Double) -> Unit,
) {
    val fmt = NumberFormat.getInstance(Locale("sk"))
    val dateFmt = SimpleDateFormat("d. MMM HH:mm", Locale("sk"))

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "+${fmt.format(entry.amount.toInt())} ${goal.unit}",
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
            )
            Spacer(Modifier.weight(1f))
            Text(
                dateFmt.format(Date(entry.timestamp)),
                style = MaterialTheme.typography.bodySmall,
                color = TextDim,
            )
            IconButton(onClick = { onDelete(entry.id, goal.id, entry.amount) }) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Zmazať",
                    tint = Danger.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
