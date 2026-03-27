package sk.mojaciele.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.cornerRadius
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import sk.mojaciele.data.AppDatabase
import sk.mojaciele.ui.MainActivity

class GoalsWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dao = AppDatabase.getInstance(context).goalDao()
        val goals = dao.getAllGoalsOnce()
        val prefs = context.getSharedPreferences("moje_ciele", Context.MODE_PRIVATE)
        val deadline = prefs.getLong("deadline", System.currentTimeMillis() + 100L * 24 * 60 * 60 * 1000)
        val daysLeft = ((deadline - System.currentTimeMillis()) / (24 * 60 * 60 * 1000)).toInt().coerceAtLeast(0)

        provideContent {
            WidgetContent(goals.map { WidgetGoal(it.name, it.target - it.current, it.unit, it.colorTag) }, daysLeft)
        }
    }
}

data class WidgetGoal(val name: String, val remaining: Int, val unit: String, val colorTag: String)

@Composable
private fun WidgetContent(goals: List<WidgetGoal>, daysLeft: Int) {
    val bg = ColorProvider(android.graphics.Color.parseColor("#14141F"))
    val textColor = ColorProvider(android.graphics.Color.WHITE)
    val dimColor = ColorProvider(android.graphics.Color.parseColor("#8888AA"))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bg)
            .cornerRadius(24.dp)
            .padding(16.dp)
            .clickable(actionStartActivity<MainActivity>()),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Horizontal.Start,
        ) {
            Text(
                "Moje Ciele",
                style = TextStyle(color = textColor, fontSize = 16.sp, fontWeight = FontWeight.Bold),
            )
            Spacer(GlanceModifier.defaultWeight())
            Text(
                "$daysLeft dní",
                style = TextStyle(color = dimColor, fontSize = 13.sp, fontWeight = FontWeight.Medium),
            )
        }

        Spacer(GlanceModifier.height(12.dp))

        goals.forEach { goal ->
            Row(
                modifier = GlanceModifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        goal.name,
                        style = TextStyle(color = dimColor, fontSize = 12.sp),
                        maxLines = 1,
                    )
                    Row(verticalAlignment = Alignment.Vertical.Bottom) {
                        Text(
                            "${goal.remaining}",
                            style = TextStyle(
                                color = textColor,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            " ${goal.unit}",
                            style = TextStyle(color = dimColor, fontSize = 12.sp),
                        )
                    }
                }
            }
        }
    }
}
