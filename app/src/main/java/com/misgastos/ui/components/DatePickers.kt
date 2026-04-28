package com.misgastos.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.misgastos.ui.theme.Accent
import com.misgastos.ui.theme.AccentLight
import com.misgastos.ui.theme.BorderLight
import com.misgastos.ui.theme.BorderMid
import com.misgastos.ui.theme.MESES
import com.misgastos.ui.theme.MisGastosTheme
import com.misgastos.ui.theme.Surface1
import com.misgastos.ui.theme.Surface2
import com.misgastos.ui.theme.TextHint
import com.misgastos.ui.theme.TextPrimary
import com.misgastos.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.util.Calendar

// ─────────────────────────────────────────────────────────────────────────────
// Ruleta genérica
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WheelPicker(
    items: List<String>,
    selectedIndex: Int,
    onSelectedChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    visibleItems: Int = 5
) {
    val itemHeight = 44.dp
    val totalHeight = itemHeight * visibleItems
    val scope = rememberCoroutineScope()
    var isAutoScrolling by remember { mutableStateOf(false) }

    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = selectedIndex
    )

    val contentPadding = itemHeight * (visibleItems / 2)
    val density = LocalDensity.current

    LaunchedEffect(selectedIndex) {
        isAutoScrolling = true
        listState.animateScrollToItem(selectedIndex)
        isAutoScrolling = false
    }

    // Detectar item centrado real
    LaunchedEffect(listState) {
        if (!listState.isScrollInProgress) {

            val layoutInfo = listState.layoutInfo
            val center = layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset / 2

            val centeredIndex = layoutInfo.visibleItemsInfo.minByOrNull {
                kotlin.math.abs(it.offset + it.size / 2 - center)
            }?.index ?: selectedIndex

            val clamped = centeredIndex.coerceIn(0, items.lastIndex)

            if (clamped != selectedIndex) {
                onSelectedChange(clamped)
            }
        }
    }

    Box(
        modifier
            .height(totalHeight)
            .clip(RoundedCornerShape(8.dp))
            .drawWithContent {
                drawContent()

                val y1 = (itemHeight * (visibleItems / 2)).toPx()
                val y2 = (itemHeight * (visibleItems / 2 + 1)).toPx()

                // Degradados
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Surface2, Color.Transparent),
                        startY = 0f, endY = y1
                    )
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, Surface2),
                        startY = y2, endY = size.height
                    )
                )

                // Líneas selector
                drawLine(Accent, Offset(0f, y1), Offset(size.width, y1), 1.5f)
                drawLine(Accent, Offset(0f, y2), Offset(size.width, y2), 1.5f)
            }
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(vertical = contentPadding),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(items) { index, label ->

                val isSelected = index == selectedIndex

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .clickable {
                            onSelectedChange(index)
                            scope.launch {
                                listState.animateScrollToItem(index)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = if (isSelected) 17.sp else 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) AccentLight else TextHint,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Dialog completo: Día / Mes / Año
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun FechaPickerDialog(
    titulo: String = "Seleccionar fecha",
    diaInicial: Int,
    mesInicial: Int,
    anioInicial: Int,
    onDismiss: () -> Unit,
    onConfirm: (dia: Int, mes: Int, anio: Int) -> Unit
) {
    val anioMin = 1900
    val anioMax = 2200
    val anios   = remember { (anioMin..anioMax).map { it.toString() } }
    val meses   = remember { MESES.toList() }

    var selAnioIdx by remember { mutableIntStateOf((anioInicial - anioMin).coerceIn(0, anios.lastIndex)) }
    var selMesIdx  by remember { mutableIntStateOf(mesInicial.coerceIn(0, 11)) }
    var selDiaIdx  by remember { mutableIntStateOf((diaInicial - 1).coerceIn(0, 30)) }

    // Días reales del mes/año seleccionado
    val diasEnMes by remember {
        derivedStateOf {
            val cal = Calendar.getInstance()
            cal.set(Calendar.YEAR,  anioMin + selAnioIdx)
            cal.set(Calendar.MONTH, selMesIdx)
            cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        }
    }
    val dias = remember(diasEnMes) {
        (1..diasEnMes).map { it.toString().padStart(2, '0') }
    }

    LaunchedEffect(diasEnMes) {
        if (selDiaIdx >= diasEnMes) selDiaIdx = diasEnMes - 1
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape  = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Surface1),
            border = BorderStroke(1.dp, BorderMid)
        ) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {

                // Título
                Text(titulo, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))

                // Fecha en tiempo real
                Text(
                    text       = "${dias.getOrElse(selDiaIdx){"01"}} de ${MESES[selMesIdx]} de ${anioMin + selAnioIdx}",
                    fontSize   = 13.sp,
                    color      = AccentLight,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(12.dp))

                // Cabeceras de columna con el mismo peso que las ruedas
                Row(Modifier.fillMaxWidth()) {
                    Text("Día", style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.weight(1f),   textAlign = TextAlign.Center)
                    Spacer(Modifier.width(1.dp))
                    Text("Mes", style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.weight(1.8f), textAlign = TextAlign.Center)
                    Spacer(Modifier.width(1.dp))
                    Text("Año", style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(4.dp))

                // Ruedas — cada columna tiene height fijo 220.dp para evitar descuadres
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Surface2)
                        .height(220.dp)           // altura fija = 5 ítems × 44.dp
                ) {
                    WheelPicker(
                        items            = dias,
                        selectedIndex    = selDiaIdx.coerceIn(0, dias.lastIndex),
                        onSelectedChange = { selDiaIdx = it },
                        modifier         = Modifier.weight(1f)
                    )
                    Box(Modifier.width(1.dp).height(220.dp).background(BorderLight))
                    WheelPicker(
                        items            = meses,
                        selectedIndex    = selMesIdx,
                        onSelectedChange = { selMesIdx = it },
                        modifier         = Modifier.weight(1.8f)
                    )
                    Box(Modifier.width(1.dp).height(220.dp).background(BorderLight))
                    WheelPicker(
                        items            = anios,
                        selectedIndex    = selAnioIdx,
                        onSelectedChange = { selAnioIdx = it },
                        modifier         = Modifier.weight(1.2f)
                    )
                }

                Spacer(Modifier.height(18.dp))

                // Botones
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
                            val dia = dias
                                .getOrElse(selDiaIdx) { "1" }
                                .trimStart('0')
                                .ifEmpty { "1" }
                                .toInt()
                            onConfirm(dia, selMesIdx, anioMin + selAnioIdx)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(10.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = Accent)
                    ) { Text("Confirmar") }
                }
            }
        }
    }
}



// ─────────────────────────────────────────────────────────────────────────────
// Botón que muestra la fecha y abre el picker al tocar
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun FechaButton(
    label: String,
    dia: Int,
    mes: Int,
    anio: Int,
    onFechaChanged: (dia: Int, mes: Int, anio: Int) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }

    Column {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Surface2)
                .border(1.dp, BorderMid, RoundedCornerShape(10.dp))
                .clickable { showPicker = true }
                .padding(horizontal = 12.dp, vertical = 11.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("📅", fontSize = 14.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    text       = "${dia.toString().padStart(2, '0')} de ${MESES[mes]} de $anio",
                    fontSize   = 13.sp,
                    color      = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }

    if (showPicker) {
        FechaPickerDialog(
            titulo      = label,
            diaInicial  = dia,
            mesInicial  = mes,
            anioInicial = anio,
            onDismiss   = { showPicker = false },
            onConfirm   = { d, m, a -> onFechaChanged(d, m, a) }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Previews
// ─────────────────────────────────────────────────────────────────────────────
@Preview(name = "FechaPicker Dialog", showBackground = true, backgroundColor = 0xFF0D0D1A)
@Composable
fun PreviewFechaPickerDialog() {
    MisGastosTheme {
        FechaPickerDialog(
            titulo      = "Fecha del movimiento",
            diaInicial  = 15,
            mesInicial  = 3,
            anioInicial = 2025,
            onDismiss   = {},
            onConfirm   = { _, _, _ -> }
        )
    }
}

@Preview(name = "FechaButton", showBackground = true, backgroundColor = 0xFF0D0D1A)
@Composable
fun PreviewFechaButton() {
    MisGastosTheme {
        Box(Modifier.padding(16.dp)) {
            FechaButton("FECHA DEL MOVIMIENTO", 15, 3, 2025) { _, _, _ -> }
        }
    }
}