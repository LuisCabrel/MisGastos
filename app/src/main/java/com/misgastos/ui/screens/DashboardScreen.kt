package com.misgastos.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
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
fun DashboardScreen(vm: GastosViewModel) {
    val mesActual    by vm.mesActual.collectAsState()
    val resumen      by vm.resumenMesActual.collectAsState()
    val movimientos  by vm.movimientosMesActual.collectAsState()
    val resumenAnual by vm.resumenAnual.collectAsState()

    var showDialog     by remember { mutableStateOf(false) }
    var editMovimiento by remember { mutableStateOf<Movimiento?>(null) }
    var filtro         by remember { mutableStateOf("todos") }

    Scaffold(
        containerColor = BgDark,
        floatingActionButton = {
            FloatingActionButton(
                onClick        = { editMovimiento = null; showDialog = true },
                containerColor = Accent,
                contentColor   = Color.White,
                shape          = RoundedCornerShape(16.dp)
            ) { Icon(Icons.Default.Add, contentDescription = "Agregar") }
        }
    ) { padding ->
        LazyColumn(
            modifier        = Modifier.fillMaxSize().padding(padding),
            contentPadding  = PaddingValues(bottom = 80.dp)
        ) {

            // ── Encabezado ────────────────────────────────────────────────
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Dashboard", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "${MESES[mesActual]} 2025",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { vm.prevMes() }) {
                            Icon(Icons.Default.ArrowBack, null,
                                tint     = TextSecondary,
                                modifier = Modifier.size(18.dp))
                        }
                        Text(
                            MESES_CORTO[mesActual],
                            color      = AccentLight,
                            fontSize   = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier   = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(onClick = { vm.nextMes() }) {
                            Icon(Icons.Default.ArrowForward, null,
                                tint     = TextSecondary,
                                modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // ── Tarjetas resumen ──────────────────────────────────────────
            item {
                val pct      = if (resumen.ingresos > 0)
                    (resumen.gastos / resumen.ingresos * 100).toInt().coerceIn(0, 100) else 0
                val barColor = when { pct > 85 -> RedNeg; pct > 60 -> YellowWarn; else -> Accent }
                val ingresoDesc = movimientos
                    .firstOrNull { it.tipo == "ingreso" }?.descripcion ?: "Sin ingreso registrado"

                Column(Modifier.padding(horizontal = 16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ResumenCard(
                            "Ingresos", "S/ ${"%.2f".format(resumen.ingresos)}",
                            ingresoDesc, GreenPos, "💰", Modifier.weight(1f)
                        )
                        ResumenCard(
                            "Gastos", "S/ ${"%.2f".format(resumen.gastos)}",
                            "${movimientos.count { it.tipo == "gasto" }} movimientos",
                            RedNeg, "💸", Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ResumenCard(
                            "Saldo",
                            "S/ ${"%.2f".format(resumen.saldo)}",
                            if (resumen.saldo >= 0) "Ahorras S/ ${"%.2f".format(resumen.saldo)}"
                            else "Deficit de S/ ${"%.2f".format(-resumen.saldo)}",
                            if (resumen.saldo >= 0) GreenPos else RedNeg,
                            "📈", Modifier.weight(1f)
                        )
                        ResumenCard(
                            "Uso", "$pct%", "del ingreso consumido",
                            YellowWarn, "🎯", Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))

                    // Barra de progreso
                    Column {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Presupuesto mensual", style = MaterialTheme.typography.bodySmall)
                            Text("$pct%", style = MaterialTheme.typography.bodySmall, color = barColor)
                        }
                        Spacer(Modifier.height(5.dp))
                        LinearProgressIndicator(
                            progress   = { pct / 100f },
                            modifier   = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color      = barColor,
                            trackColor = Surface3
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // ── Panel movimientos ─────────────────────────────────────────
            item {
                PanelCard(Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Movimientos", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Todos", "Ingresos", "Gastos").forEach { f ->
                                FilterChip(f, filtro == f.lowercase()) { filtro = f.lowercase() }
                            }
                        }
                    }
                    MGDivider()
                }
            }

            // ── Lista de movimientos ──────────────────────────────────────
            val lista = when (filtro) {
                "ingresos" -> movimientos.filter { it.tipo == "ingreso" }
                "gastos"   -> movimientos.filter { it.tipo == "gasto" }
                else       -> movimientos
            }

            if (lista.isEmpty()) {
                item {
                    PanelCard(Modifier.padding(horizontal = 16.dp)) {
                        Column(
                            Modifier.fillMaxWidth().padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("📭", fontSize = 28.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Sin movimientos este mes", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Toca + para agregar uno",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            } else {
                items(lista, key = { it.id }) { mov ->
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        PanelCard {
                            val icon = if (mov.tipo == "ingreso") "💰"
                                       else CatIcons[mov.categoria] ?: "📦"
                            MovimientoItem(
                                icon       = icon,
                                nombre     = mov.descripcion,
                                categoria  = if (mov.tipo == "ingreso") "Ingreso" else mov.categoria,
                                monto      = mov.monto,
                                tipo       = mov.tipo,
                                mesNombre  = MESES[mov.mes],
                                onClick    = { editMovimiento = mov; showDialog = true }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }

            // ── Categorias ────────────────────────────────────────────────
            item {
                val gastoTotal = resumen.gastos
                val cats = movimientos
                    .filter { it.tipo == "gasto" }
                    .groupBy { it.categoria }
                    .mapValues { e -> e.value.sumOf { it.monto } }
                    .toList()
                    .sortedByDescending { it.second }

                if (cats.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    PanelCard(Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            "Por categoria",
                            style    = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                        MGDivider()
                        cats.forEach { (cat, monto) ->
                            CategoriaBar(cat, monto, gastoTotal, CatColors[cat] ?: TextHint)
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }

            // ── Grafico anual ─────────────────────────────────────────────
            item {
                if (resumenAnual.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    PanelCard(Modifier.padding(horizontal = 16.dp)) {
                        Row(
                            Modifier.padding(14.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Text("Evolucion 2025", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                LeyendaDot(GreenPos, "Ingreso")
                                LeyendaDot(RedNeg,   "Gasto")
                            }
                        }
                        MGDivider()
                        val maxVal = resumenAnual
                            .maxOfOrNull { maxOf(it.ingresos, it.gastos) } ?: 1.0
                        Row(
                            Modifier.padding(12.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            resumenAnual.forEach { r ->
                                AnualBarGroup(
                                    ingreso  = r.ingresos,
                                    gasto    = r.gastos,
                                    maxVal   = maxVal,
                                    mesCorto = MESES_CORTO[r.mes],
                                    isActive = r.mes == mesActual,
                                    onClick  = { vm.setMes(r.mes) }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    if (showDialog) {
        MovimientoDialog(
            movimiento    = editMovimiento,
            mesPorDefecto = mesActual,
            onDismiss     = { showDialog = false },
            onSave        = { vm.guardar(it) },
            onDelete      = { vm.eliminar(it) }
        )
    }
}

@Composable
private fun LeyendaDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(7.dp)
                .clip(RoundedCornerShape(50))
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 10.sp, color = TextHint)
    }
}
