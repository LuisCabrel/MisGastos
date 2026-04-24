package com.misgastos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.misgastos.data.entities.Movimiento
import com.misgastos.ui.components.*
import com.misgastos.ui.theme.*
import com.misgastos.viewmodel.GastosViewModel

@Composable
fun HistorialScreen(vm: GastosViewModel) {
    val todos      by vm.todosMovimientos.collectAsState()
    val anual      by vm.resumenAnual.collectAsState()
    val mesActual  by vm.mesActual.collectAsState()

    var filtro     by remember { mutableStateOf("todos") }
    var showDialog by remember { mutableStateOf(false) }
    var editMov    by remember { mutableStateOf<Movimiento?>(null) }

    val lista = when (filtro) {
        "ingresos" -> todos.filter { it.tipo == "ingreso" }
        "gastos"   -> todos.filter { it.tipo == "gasto" }
        else       -> todos
    }

    // Agrupa por mes descendente
    val porMes = lista
        .groupBy { it.mes }
        .toSortedMap(compareByDescending { it })

    Scaffold(
        containerColor = BgDark,
        floatingActionButton = {
            FloatingActionButton(
                onClick        = { editMov = null; showDialog = true },
                containerColor = Accent,
                contentColor   = Color.White,
                shape          = RoundedCornerShape(16.dp)
            ) { Icon(Icons.Default.Add, contentDescription = "Agregar") }
        }
    ) { padding ->
        LazyColumn(
            modifier       = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {

            // ── Encabezado ────────────────────────────────────────────────
            item {
                Column(Modifier.padding(16.dp)) {
                    Text("Historial 2025", style = MaterialTheme.typography.headlineMedium)
                    Text("Todos los movimientos del anio", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // ── Resumen anual ─────────────────────────────────────────────
            item {
                val totalI = anual.sumOf { it.ingresos }
                val totalG = anual.sumOf { it.gastos }
                val totalS = totalI - totalG
                Row(
                    Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ResumenCard(
                        "Total ingresos", "S/ ${"%.2f".format(totalI)}",
                        "Anio 2025", GreenPos, "💰", Modifier.weight(1f)
                    )
                    ResumenCard(
                        "Total gastos", "S/ ${"%.2f".format(totalG)}",
                        "Anio 2025", RedNeg, "💸", Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                PanelCard(Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text("Ahorro acumulado 2025", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "S/ ${"%.2f".format(totalS)}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            fontSize   = 16.sp,
                            color      = if (totalS >= 0) GreenPos else RedNeg
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // ── Chips de filtro ───────────────────────────────────────────
            item {
                Row(
                    Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("todos", "ingresos", "gastos").forEach { f ->
                        FilterChip(
                            label    = f.replaceFirstChar { it.uppercase() },
                            selected = filtro == f,
                            onClick  = { filtro = f }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // ── Sin datos ─────────────────────────────────────────────────
            if (porMes.isEmpty()) {
                item {
                    PanelCard(Modifier.padding(horizontal = 16.dp)) {
                        Column(
                            Modifier.fillMaxWidth().padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("📭", fontSize = 28.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Sin movimientos", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // ── Movimientos agrupados por mes ─────────────────────────────
            porMes.forEach { (mes, movs) ->
                val r = anual.getOrNull(mes)

                // Cabecera de mes
                item(key = "header_$mes") {
                    Row(
                        Modifier
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text(
                            "${MESES[mes]} 2025",
                            style = MaterialTheme.typography.titleMedium
                        )
                        val s = r?.saldo ?: 0.0
                        Text(
                            "Saldo: S/ ${"%.2f".format(s)}",
                            fontSize   = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color      = if (s >= 0) GreenPos else RedNeg,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Movimientos del mes
                items(movs, key = { it.id }) { mov ->
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        PanelCard {
                            val icon = if (mov.tipo == "ingreso") "💰"
                                       else CatIcons[mov.categoria] ?: "📦"
                            MovimientoItem(
                                icon      = icon,
                                nombre    = mov.descripcion,
                                categoria = if (mov.tipo == "ingreso") "Ingreso" else mov.categoria,
                                monto     = mov.monto,
                                tipo      = mov.tipo,
                                mesNombre = MESES[mov.mes],
                                onClick   = { editMov = mov; showDialog = true }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }

                item(key = "space_$mes") { Spacer(Modifier.height(8.dp)) }
            }
        }
    }

    if (showDialog) {
        MovimientoDialog(
            movimiento    = editMov,
            mesPorDefecto = mesActual,
            onDismiss     = { showDialog = false },
            onSave        = { vm.guardar(it) },
            onDelete      = { vm.eliminar(it) }
        )
    }
}
