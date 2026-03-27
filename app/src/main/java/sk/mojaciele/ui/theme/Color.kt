package sk.mojaciele.ui.theme

import androidx.compose.ui.graphics.Color

val Background = Color(0xFF0A0A0F)
val Surface = Color(0xFF14141F)
val Surface2 = Color(0xFF1E1E2E)
val TextPrimary = Color(0xFFF0F0F5)
val TextDim = Color(0xFF8888AA)

val AccentWork = Color(0xFF6C5CE7)
val AccentPersonal = Color(0xFF00CEC9)
val AccentPro = Color(0xFFFD79A8)
val AccentMoney = Color(0xFFFDCB6E)
val Danger = Color(0xFFE74C3C)

fun goalColor(colorTag: String): Color = when (colorTag) {
    "work" -> AccentWork
    "personal" -> AccentPersonal
    "pro" -> AccentPro
    "money" -> AccentMoney
    else -> AccentWork
}
