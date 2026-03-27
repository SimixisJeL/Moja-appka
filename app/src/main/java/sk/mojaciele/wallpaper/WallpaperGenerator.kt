package sk.mojaciele.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import sk.mojaciele.data.AppDatabase

object WallpaperGenerator {

    private val colorMap = mapOf(
        "work" to Color.parseColor("#6C5CE7"),
        "personal" to Color.parseColor("#00CEC9"),
        "pro" to Color.parseColor("#FD79A8"),
        "money" to Color.parseColor("#FDCB6E"),
    )

    suspend fun generateAndSetLockScreen(context: Context) = withContext(Dispatchers.Default) {
        val dao = AppDatabase.getInstance(context).goalDao()
        val goals = dao.getAllGoalsOnce()
        val prefs = context.getSharedPreferences("moje_ciele", Context.MODE_PRIVATE)
        val deadline = prefs.getLong("deadline", System.currentTimeMillis() + 100L * 24 * 60 * 60 * 1000)
        val daysLeft = ((deadline - System.currentTimeMillis()) / (24 * 60 * 60 * 1000)).toInt().coerceAtLeast(0)

        val w = 1080
        val h = 2400
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background
        val bgPaint = Paint()
        bgPaint.shader = LinearGradient(0f, 0f, 0f, h.toFloat(),
            Color.parseColor("#0A0A14"), Color.parseColor("#0F0F1E"), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Grid pattern
        val gridPaint = Paint().apply { color = Color.parseColor("#08FFFFFF"); strokeWidth = 1f }
        for (x in 0..w step 60) canvas.drawLine(x.toFloat(), 0f, x.toFloat(), h.toFloat(), gridPaint)
        for (y in 0..h step 60) canvas.drawLine(0f, y.toFloat(), w.toFloat(), y.toFloat(), gridPaint)

        // Title (below lock screen clock area)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = 52f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
        }
        var startY = 750f
        canvas.drawText("Moje Ciele", w / 2f, startY, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#66FFFFFF"); textSize = 32f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
        }
        canvas.drawText("$daysLeft dní zostáva", w / 2f, startY + 50, subPaint)

        // Goal cards
        var y = startY + 130
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0AFFFFFF") }
        val barBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0FFFFFFF") }

        goals.forEach { goal ->
            val remaining = (goal.target - goal.current).coerceAtLeast(0)
            val percent = if (goal.target > 0) (goal.current.toFloat() / goal.target * 100).toInt() else 0
            val accentColor = colorMap[goal.colorTag] ?: Color.WHITE

            val cardX = 80f
            val cardW = (w - 160).toFloat()
            val cardH = 220f

            // Card bg
            canvas.drawRoundRect(cardX, y, cardX + cardW, y + cardH, 32f, 32f, cardPaint)

            // Color bar
            val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
            canvas.drawRoundRect(cardX, y, cardX + 8, y + cardH, 32f, 32f, barPaint)

            // Category
            val catPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#59FFFFFF"); textSize = 22f; typeface = Typeface.DEFAULT_BOLD
            }
            canvas.drawText(goal.category.uppercase(), cardX + 36, y + 45, catPaint)

            // Name
            val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#B3FFFFFF"); textSize = 28f; typeface = Typeface.DEFAULT_BOLD
            }
            canvas.drawText(goal.name, cardX + 36, y + 85, namePaint)

            // Big number
            val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE; textSize = 64f; typeface = Typeface.DEFAULT_BOLD
            }
            canvas.drawText("$remaining", cardX + 36, y + 165, numPaint)

            val numWidth = numPaint.measureText("$remaining")
            val unitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#66FFFFFF"); textSize = 26f
            }
            canvas.drawText("${goal.unit} zostáva", cardX + 36 + numWidth + 14, y + 165, unitPaint)

            // Progress bar
            val barY = y + cardH - 30
            val barW = cardW - 72
            canvas.drawRoundRect(cardX + 36, barY, cardX + 36 + barW, barY + 8, 4f, 4f, barBgPaint)
            canvas.drawRoundRect(cardX + 36, barY, cardX + 36 + barW * (percent / 100f), barY + 8, 4f, 4f, barPaint)

            // Percent
            val pctPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#80FFFFFF"); textSize = 26f; typeface = Typeface.DEFAULT_BOLD
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText("$percent%", cardX + cardW - 36, y + 45, pctPaint)

            y += cardH + 20
        }

        // Set as lock screen wallpaper
        val wm = WallpaperManager.getInstance(context)
        wm.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
    }
}
