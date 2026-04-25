package com.misgastos.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.misgastos.ui.theme.*

// ── Panel con borde ──────────────────────────────────────────────────────────
@Composable
fun PanelCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(containerColor = Surface1),
        shape    = RoundedCornerShape(14.dp),
        border   = BorderStroke(1.dp, BorderLight),
    ) { Column(content = content) }
}

// ── Tarjeta de resumen ───────────────────────────────────────────────────────
@Composable
fun ResumenCard(
    label: String, valor: String, sub: String,
    color: Color, icon: String, modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors   = CardDefaults.cardColors(containerColor = Surface1),
        shape    = RoundedCornerShape(14.dp),
        border   = BorderStroke(1.dp, BorderLight)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(icon, fontSize = 14.sp)
                Spacer(Modifier.width(6.dp))
                Text(label, style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                valor,
                fontSize     = 20.sp,
                fontWeight   = FontWeight.SemiBold,
                color        = color,
                fontFamily   = FontFamily.Monospace,
                letterSpacing = (-0.5).sp
            )
            Spacer(Modifier.height(3.dp))
            Text(sub, style = MaterialTheme.typography.bodySmall)
        }
    }
}

// ── Fila de movimiento ───────────────────────────────────────────────────────
@Composable
fun MovimientoItem(
    icon: String, nombre: String, categoria: String,
    monto: Double, tipo: String, mesNombre: String,
    onClick: () -> Unit
) {
    val isIngreso   = tipo == "ingreso"
    val amountColor = if (isIngreso) GreenPos else RedNeg
    val prefix      = if (isIngreso) "+" else "-"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.padding(bottom = 8.dp).size(36.dp).clip(RoundedCornerShape(9.dp)).background(Surface3),
            contentAlignment = Alignment.Center
        ) { Text(icon, fontSize = 16.sp) }

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(nombre,    style = MaterialTheme.typography.bodyLarge,  maxLines = 1)
            Text("$categoria · $mesNombre", style = MaterialTheme.typography.bodySmall)
        }

        Text(
            "$prefix S/ ${"%.2f".format(monto)}",
            color        = amountColor,
            fontFamily   = FontFamily.Monospace,
            fontWeight   = FontWeight.Medium,
            fontSize     = 13.sp
        )
        Spacer(Modifier.width(8.dp))
        Text("✏", fontSize = 12.sp, color = TextHint)
    }
}

// ── Barra de categoria ───────────────────────────────────────────────────────
@Composable
fun CategoriaBar(nombre: String, monto: Double, total: Double, color: Color) {
    val pct = if (total > 0) (monto / total).coerceIn(0.0, 1.0).toFloat() else 0f
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(CatIcons[nombre] ?: "📦", fontSize = 13.sp)
                Spacer(Modifier.width(6.dp))
                Text(nombre, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                "S/ ${"%.2f".format(monto)}",
                style      = MaterialTheme.typography.bodyMedium,
                color      = TextPrimary,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(Modifier.height(5.dp))
        LinearProgressIndicator(
            progress     = { pct },
            modifier     = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
            color        = color,
            trackColor   = Surface3,
        )
        Spacer(Modifier.height(2.dp))
        Text("${(pct * 100).toInt()}% del total de gastos", style = MaterialTheme.typography.bodySmall)
    }
}

// ── Chip de filtro ───────────────────────────────────────────────────────────
@Composable
fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val bg     = if (selected) AccentBg        else Color.Transparent
    val border = if (selected) Accent          else BorderMid
    val text   = if (selected) AccentLight     else TextSecondary

    Box(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            label,
            color      = text,
            fontSize   = 12.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
        )
    }
}

// ── Grupo de barra anual ─────────────────────────────────────────────────────
@Composable
fun AnualBarGroup(
    ingreso: Double, gasto: Double, maxVal: Double,
    mesCorto: String, isActive: Boolean, onClick: () -> Unit
) {
    val hi    = if (maxVal > 0) ((ingreso / maxVal) * 70).coerceAtLeast(2.0).dp else 2.dp
    val hg    = if (maxVal > 0) ((gasto   / maxVal) * 70).coerceAtLeast(2.0).dp else 2.dp
    val alpha = if (isActive) 1f else 0.45f

    Column(
        Modifier.width(36.dp).clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.height(70.dp), verticalAlignment = Alignment.Bottom) {
            Box(Modifier.width(7.dp).height(hi)
                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                .background(GreenPos.copy(alpha = alpha)))
            Spacer(Modifier.width(2.dp))
            Box(Modifier.width(7.dp).height(hg)
                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                .background(RedNeg.copy(alpha = alpha)))
        }
        Spacer(Modifier.height(4.dp))
        Text(
            mesCorto,
            fontSize   = 9.sp,
            color      = if (isActive) AccentLight else TextHint,
            fontWeight = if (isActive) FontWeight.Medium else FontWeight.Normal
        )
    }
}

// ── Divider ──────────────────────────────────────────────────────────────────
@Composable
fun MGDivider() = HorizontalDivider(color = BorderLight, thickness = 1.dp)
