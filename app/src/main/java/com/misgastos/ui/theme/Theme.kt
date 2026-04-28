package com.misgastos.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ── Colores ─────────────────────────────────────────────────────────────────
val BgDark         = Color(0xFF0D0D1A)
val Surface1       = Color(0xFF141424)
val Surface2       = Color(0xFF1C1C30)
val Surface3       = Color(0xFF232338)
val Accent         = Color(0xFF7C6DF0)
val AccentLight    = Color(0xFFA396F7)
val AccentBg       = Color(0x1F7C6DF0)
val GreenPos       = Color(0xFF2DD4A0)
val GreenBg        = Color(0x1A2DD4A0)
val RedNeg         = Color(0xFFF07070)
val RedBg          = Color(0x1AF07070)
val YellowWarn     = Color(0xFFF0C060)
val YellowBg       = Color(0x1AF0C060)
val TextPrimary    = Color(0xFFE8E8F0)
val TextSecondary  = Color(0xFF8888AA)
val TextHint       = Color(0xFF555570)
val BorderLight    = Color(0x12FFFFFF)
val BorderMid      = Color(0x1FFFFFFF)

// ── Categorias ───────────────────────────────────────────────────────────────
val CatColors = mapOf(
    "Compras"         to Color(0xFFF07070),
    "Comida"          to Color(0xFFF0C060),
    "Servicios"       to Color(0xFF60A0F0),
    "Transporte"      to Color(0xFF7C6DF0),
    "Salud"           to Color(0xFF2DD4A0),
    "Entretenimiento" to Color(0xFFD060B0),
    "Educacion"       to Color(0xFF60C0F0),
    "Ropa"            to Color(0xFFF09060),
    "Otro"            to Color(0xFF8888AA),
    "Ingreso"         to Color(0xFF2DD4A0),
)

val CatIcons = mapOf(
    "Compras"         to "🛒",
    "Comida"          to "🍔",
    "Servicios"       to "💡",
    "Transporte"      to "🚌",
    "Salud"           to "💊",
    "Entretenimiento" to "🎬",
    "Educacion"       to "📚",
    "Ropa"            to "👕",
    "Otro"            to "📦",
    "Ingreso"         to "💰",
)

val CATEGORIAS    = listOf("Compras","Comida","Servicios","Transporte","Salud","Entretenimiento","Educacion","Ropa","Otro")
val MESES         = listOf("Enero","Febrero","Marzo","Abril","Mayo","Junio","Julio","Agosto","Septiembre","Octubre","Noviembre","Diciembre")
val MESES_CORTO   = listOf("Ene","Feb","Mar","Abr","May","Jun","Jul","Ago","Sep","Oct","Nov","Dic")

// ── Tema ─────────────────────────────────────────────────────────────────────
private val DarkColors = darkColorScheme(
    primary          = Accent,
    onPrimary        = Color.White,
    primaryContainer = AccentBg,
    background       = BgDark,
    surface          = Surface1,
    surfaceVariant   = Surface2,
    onBackground     = TextPrimary,
    onSurface        = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline          = BorderLight,
    error            = RedNeg,
)

@Composable
fun MisGastosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = Typography(
            headlineLarge  = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
            headlineMedium = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
            titleLarge     = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
            titleMedium    = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
            bodyLarge      = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal,  color = TextPrimary),
            bodyMedium     = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal,  color = TextSecondary),
            bodySmall      = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Normal,  color = TextHint),
            labelSmall     = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Medium,  color = TextHint, letterSpacing = 0.5.sp),
        ),
        content = content
    )
}
