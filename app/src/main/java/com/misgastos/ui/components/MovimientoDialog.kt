package com.misgastos.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.misgastos.data.entities.Movimiento
import com.misgastos.ui.theme.*
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovimientoDialog(
    movimiento: Movimiento?,
    mesPorDefecto: Int,
    anioPorDefecto: Int = Calendar.getInstance().get(Calendar.YEAR),
    aniosDisponibles: List<Int> = listOf(Calendar.getInstance().get(Calendar.YEAR)),
    onDismiss: () -> Unit,
    onSave: (Movimiento) -> Unit,
    onDelete: ((Int) -> Unit)? = null
) {
    val esNuevo = movimiento == null

    var tipo            by remember { mutableStateOf(movimiento?.tipo ?: "gasto") }
    var monto           by remember { mutableStateOf(if (esNuevo) "" else "%.2f".format(movimiento!!.monto)) }
    var descripcion     by remember { mutableStateOf(movimiento?.descripcion ?: "") }
    var categoria       by remember { mutableStateOf(movimiento?.categoria ?: "Compras") }
    var mesSeleccionado by remember { mutableIntStateOf(movimiento?.mes ?: mesPorDefecto) }
    var anioSeleccionado by remember { mutableIntStateOf(movimiento?.anio ?: anioPorDefecto) }

    // Asegura que el año actual siempre esté disponible
    val todosLosAnios = remember(aniosDisponibles, anioPorDefecto) {
        (aniosDisponibles + anioPorDefecto).distinct().sorted()
    }

    var expandedCat  by remember { mutableStateOf(false) }
    var expandedMes  by remember { mutableStateOf(false) }
    var expandedAnio by remember { mutableStateOf(false) }
    var errorMonto   by remember { mutableStateOf(false) }
    var errorDesc    by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape  = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Surface1),
            border = BorderStroke(1.dp, BorderMid)
        ) {
            Column(Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {

                // Cabecera
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        if (esNuevo) "Nuevo movimiento" else "Editar movimiento",
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar",
                            tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))

                // Tipo
                Text("TIPO", style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TipoBtn("↑  Ingreso", tipo == "ingreso", GreenPos, GreenBg, Modifier.weight(1f)) { tipo = "ingreso" }
                    TipoBtn("↓  Gasto",   tipo == "gasto",   RedNeg,  RedBg,   Modifier.weight(1f)) { tipo = "gasto" }
                }
                Spacer(Modifier.height(14.dp))

                // Monto
                Text("MONTO (S/)", style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value         = monto,
                    onValueChange = { monto = it; errorMonto = false },
                    modifier      = Modifier.fillMaxWidth(),
                    placeholder   = { Text("0.00", fontFamily = FontFamily.Monospace, color = TextHint) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError       = errorMonto,
                    singleLine    = true,
                    textStyle     = LocalTextStyle.current.copy(
                        fontFamily = FontFamily.Monospace, fontSize = 22.sp, fontWeight = FontWeight.SemiBold
                    ),
                    colors = fieldColors()
                )
                if (errorMonto) Text("Ingresa un monto valido mayor a 0", color = RedNeg, fontSize = 11.sp)
                Spacer(Modifier.height(12.dp))

                // Descripcion
                Text("DESCRIPCION", style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value         = descripcion,
                    onValueChange = { descripcion = it; errorDesc = false },
                    modifier      = Modifier.fillMaxWidth(),
                    placeholder   = { Text("Ej: Sueldo, Supermercado...", color = TextHint) },
                    isError       = errorDesc,
                    singleLine    = true,
                    colors        = fieldColors()
                )
                if (errorDesc) Text("Escribe una descripcion", color = RedNeg, fontSize = 11.sp)
                Spacer(Modifier.height(12.dp))

                // Categoria (solo gastos)
                if (tipo == "gasto") {
                    Text("CATEGORIA", style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(6.dp))
                    ExposedDropdownMenuBox(expanded = expandedCat, onExpandedChange = { expandedCat = it }) {
                        OutlinedTextField(
                            value         = "${CatIcons[categoria] ?: "📦"}  $categoria",
                            onValueChange = {},
                            readOnly      = true,
                            modifier      = Modifier.menuAnchor().fillMaxWidth(),
                            trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expandedCat) },
                            colors        = fieldColors()
                        )
                        ExposedDropdownMenu(expanded = expandedCat, onDismissRequest = { expandedCat = false },
                            modifier = Modifier.background(Surface2)) {
                            CATEGORIAS.forEach { cat ->
                                DropdownMenuItem(
                                    text    = { Text("${CatIcons[cat] ?: "📦"}  $cat", color = TextPrimary) },
                                    onClick = { categoria = cat; expandedCat = false }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                // Mes y Año en fila
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("MES", style = MaterialTheme.typography.labelSmall)
                        Spacer(Modifier.height(6.dp))
                        ExposedDropdownMenuBox(expanded = expandedMes, onExpandedChange = { expandedMes = it }) {
                            OutlinedTextField(
                                value         = MESES_CORTO[mesSeleccionado],
                                onValueChange = {},
                                readOnly      = true,
                                modifier      = Modifier.menuAnchor().fillMaxWidth(),
                                trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expandedMes) },
                                colors        = fieldColors()
                            )
                            ExposedDropdownMenu(expanded = expandedMes, onDismissRequest = { expandedMes = false },
                                modifier = Modifier.background(Surface2)) {
                                MESES.forEachIndexed { idx, nombre ->
                                    DropdownMenuItem(
                                        text    = { Text(nombre, color = TextPrimary) },
                                        onClick = { mesSeleccionado = idx; expandedMes = false }
                                    )
                                }
                            }
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text("AÑO", style = MaterialTheme.typography.labelSmall)
                        Spacer(Modifier.height(6.dp))
                        ExposedDropdownMenuBox(expanded = expandedAnio, onExpandedChange = { expandedAnio = it }) {
                            OutlinedTextField(
                                value         = anioSeleccionado.toString(),
                                onValueChange = {},
                                readOnly      = true,
                                modifier      = Modifier.menuAnchor().fillMaxWidth(),
                                trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expandedAnio) },
                                colors        = fieldColors()
                            )
                            ExposedDropdownMenu(expanded = expandedAnio, onDismissRequest = { expandedAnio = false },
                                modifier = Modifier.background(Surface2)) {
                                todosLosAnios.forEach { anio ->
                                    DropdownMenuItem(
                                        text    = { Text(anio.toString(), color = TextPrimary) },
                                        onClick = { anioSeleccionado = anio; expandedAnio = false }
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))

                // Eliminar
                if (!esNuevo && onDelete != null) {
                    Button(
                        onClick  = { onDelete(movimiento!!.id); onDismiss() },
                        modifier = Modifier.fillMaxWidth(),
                        colors   = ButtonDefaults.buttonColors(containerColor = RedBg, contentColor = RedNeg),
                        shape    = RoundedCornerShape(10.dp)
                    ) { Text("Eliminar movimiento") }
                    Spacer(Modifier.height(8.dp))
                }

                // Cancelar / Guardar
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick  = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(10.dp),
                        colors   = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                        border   = BorderStroke(1.dp, BorderMid)
                    ) { Text("Cancelar") }

                    Button(
                        onClick = {
                            val m = monto.toDoubleOrNull()
                            if (m == null || m <= 0) { errorMonto = true; return@Button }
                            if (descripcion.isBlank()) { errorDesc = true; return@Button }
                            onSave(Movimiento(
                                id          = movimiento?.id ?: 0,
                                descripcion = descripcion.trim(),
                                monto       = m,
                                tipo        = tipo,
                                categoria   = if (tipo == "gasto") categoria else "",
                                mes         = mesSeleccionado,
                                anio        = anioSeleccionado
                            ))
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(10.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = Accent)
                    ) { Text("Guardar") }
                }
            }
        }
    }
}

@Composable
private fun TipoBtn(label: String, active: Boolean, color: Color, bg: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) bg else Color.Transparent)
            .border(1.dp, if (active) color else BorderMid, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (active) color else TextSecondary, fontSize = 13.sp,
            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal)
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor      = Accent,
    unfocusedBorderColor    = BorderMid,
    focusedTextColor        = TextPrimary,
    unfocusedTextColor      = TextPrimary,
    cursorColor             = Accent,
    focusedContainerColor   = Surface2,
    unfocusedContainerColor = Surface2,
    focusedLabelColor       = AccentLight,
)

// ─────────────────────────────────────────────────────────────────────────────
// PREVIEWS
// ─────────────────────────────────────────────────────────────────────────────
@Preview(name = "Dialog - Nuevo gasto", showBackground = true, backgroundColor = 0xFF0D0D1A)
@Composable
fun PreviewDialogNuevoGasto() {
    MisGastosTheme {
        MovimientoDialog(
            movimiento       = null,
            mesPorDefecto    = 3,
            anioPorDefecto   = 2025,
            aniosDisponibles = listOf(2024, 2025),
            onDismiss        = {},
            onSave           = {}
        )
    }
}

@Preview(name = "Dialog - Editar ingreso", showBackground = true, backgroundColor = 0xFF0D0D1A)
@Composable
fun PreviewDialogEditarIngreso() {
    MisGastosTheme {
        MovimientoDialog(
            movimiento       = Movimiento(1, "Sueldo + freelance", 1350.0, "ingreso", "", 3, 2025),
            mesPorDefecto    = 3,
            anioPorDefecto   = 2025,
            aniosDisponibles = listOf(2024, 2025),
            onDismiss        = {},
            onSave           = {},
            onDelete         = {}
        )
    }
}

@Preview(name = "Dialog - Editar gasto", showBackground = true, backgroundColor = 0xFF0D0D1A)
@Composable
fun PreviewDialogEditarGasto() {
    MisGastosTheme {
        MovimientoDialog(
            movimiento       = Movimiento(2, "Supermercado Wong", 180.0, "gasto", "Compras", 3, 2025),
            mesPorDefecto    = 3,
            anioPorDefecto   = 2025,
            aniosDisponibles = listOf(2024, 2025),
            onDismiss        = {},
            onSave           = {},
            onDelete         = {}
        )
    }
}
