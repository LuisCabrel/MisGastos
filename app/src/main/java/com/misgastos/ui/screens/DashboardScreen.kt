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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.misgastos.data.entities.Movimiento
import com.misgastos.ui.components.*
import com.misgastos.ui.theme.*
import com.misgastos.viewmodel.GastosViewModel
import com.misgastos.viewmodel.ResumenMes

@Composable
fun DashboardScreen(vm: GastosViewModel) {
    val mesActual        by vm.mesActual.collectAsState()
    val anioActual       by vm.anioActual.collectAsState()
    val resumen          by vm.resumenMesActual.collectAsState()
    val movimientos      by vm.movimientosMesActual.collectAsState()
    val resumenAnual     by vm.resumenAnual.collectAsState()
    val aniosDisponibles by vm.aniosDisponibles.collectAsState()

    var showDialog     by remember { mutableStateOf(false) }
    var editMovimiento by remember { mutableStateOf<Movimiento?>(null) }
    var filtro         by remember { mutableStateOf("todos") }

    DashboardContent(
        mesActual        = mesActual,
        anioActual       = anioActual,
        resumen          = resumen,
        movimientos      = movimientos,
        resumenAnual     = resumenAnual,
        aniosDisponibles = aniosDisponibles,
        filtro           = filtro,
        onFiltroChange    = { filtro = it },
        onPrevMes         = { vm.prevMes() },
        onNextMes         = { vm.nextMes() },
        onPrevAnio        = { vm.prevAnio() },
        onNextAnio        = { vm.nextAnio() },
        onSetMes          = { vm.setMes(it) },
        onAddClick        = { editMovimiento = null; showDialog = true },
        onMovimientoClick = { editMovimiento = it; showDialog = true }
    )

    if (showDialog) {
        MovimientoDialog(
            movimiento       = editMovimiento,
            diaDefault       = vm.diaHoy,
            mesPorDefecto    = mesActual,
            anioPorDefecto   = anioActual,
            aniosDisponibles = aniosDisponibles,
            onDismiss        = { showDialog = false },
            onSave           = { vm.guardar(it) },
            onDelete         = { vm.eliminar(it) }
        )
    }
}

@Composable
fun DashboardContent(
    mesActual: Int,
    anioActual: Int,
    resumen: ResumenMes,
    movimientos: List<Movimiento>,
    resumenAnual: List<ResumenMes>,
    aniosDisponibles: List<Int>,
    filtro: String,
    onFiltroChange: (String) -> Unit,
    onPrevMes: () -> Unit,
    onNextMes: () -> Unit,
    onPrevAnio: () -> Unit,
    onNextAnio: () -> Unit,
    onSetMes: (Int) -> Unit,
    onAddClick: () -> Unit,
    onMovimientoClick: (Movimiento) -> Unit
) {
    val pct      = if (resumen.ingresos > 0) (resumen.gastos / resumen.ingresos * 100).toInt().coerceIn(0, 100) else 0
    val barColor = when { pct > 85 -> RedNeg; pct > 60 -> YellowWarn; else -> Accent }
    val ingresoDesc = movimientos.firstOrNull { it.tipo == "ingreso" }?.descripcion ?: "Sin ingreso registrado"

    Scaffold(
        containerColor = BgDark,
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick, containerColor = Accent,
                contentColor = Color.White, shape = RoundedCornerShape(16.dp)) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier       = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {

            // ── Encabezado con navegacion mes y año ───────────────────────
            item {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text("Dashboard", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(10.dp))

                    // Selector de año
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        IconButton(onClick = onPrevAnio, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.ArrowBack, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            anioActual.toString(),
                            style      = MaterialTheme.typography.titleMedium,
                            color      = AccentLight,
                            fontWeight = FontWeight.SemiBold,
                            modifier   = Modifier.padding(horizontal = 16.dp)
                        )
                        IconButton(onClick = onNextAnio, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.ArrowForward, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Selector de mes
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onPrevMes) {
                            Icon(Icons.Default.ArrowBack, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                        Text(
                            MESES[mesActual],
                            style      = MaterialTheme.typography.titleLarge,
                            color      = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                        IconButton(onClick = onNextMes) {
                            Icon(Icons.Default.ArrowForward, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // ── Tarjetas resumen ──────────────────────────────────────────
            item {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ResumenCard("Ingresos", "S/ ${"%.2f".format(resumen.ingresos)}", ingresoDesc, GreenPos, "💰", Modifier.weight(1f))
                        ResumenCard("Gastos",   "S/ ${"%.2f".format(resumen.gastos)}", "${movimientos.count { it.tipo == "gasto" }} movimientos", RedNeg, "💸", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ResumenCard(
                            "Saldo", "S/ ${"%.2f".format(resumen.saldo)}",
                            if (resumen.saldo >= 0) "Ahorras S/ ${"%.2f".format(resumen.saldo)}" else "Deficit S/ ${"%.2f".format(-resumen.saldo)}",
                            if (resumen.saldo >= 0) GreenPos else RedNeg, "📈", Modifier.weight(1f)
                        )
                        ResumenCard("Uso", "$pct%", "del ingreso consumido", YellowWarn, "🎯", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Presupuesto mensual", style = MaterialTheme.typography.bodySmall)
                            Text("$pct%", style = MaterialTheme.typography.bodySmall, color = barColor)
                        }
                        Spacer(Modifier.height(5.dp))
                        LinearProgressIndicator(
                            progress   = { pct / 100f },
                            modifier   = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color      = barColor, trackColor = Surface3
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // ── Movimientos ───────────────────────────────────────────────
            item {
                PanelCard(Modifier.padding(horizontal = 16.dp)) {
                    Row(Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Movimientos", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Todos","Ingresos","Gastos").forEach { f ->
                                FilterChip(f, filtro == f.lowercase()) { onFiltroChange(f.lowercase()) }
                            }
                        }
                    }
                    MGDivider()
                }
            }

            val lista = when (filtro) {
                "ingresos" -> movimientos.filter { it.tipo == "ingreso" }
                "gastos"   -> movimientos.filter { it.tipo == "gasto" }
                else       -> movimientos
            }

            if (lista.isEmpty()) {
                item {
                    PanelCard(Modifier.padding(horizontal = 16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📭", fontSize = 28.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Sin movimientos en ${MESES[mesActual]} $anioActual", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(4.dp))
                            Text("Toca + para agregar uno", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            } else {
                items(lista, key = { it.id }) { mov ->
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        PanelCard {
                            MovimientoItem(
                                icon      = if (mov.tipo == "ingreso") "💰" else CatIcons[mov.categoria] ?: "📦",
                                nombre    = mov.descripcion,
                                categoria = if (mov.tipo == "ingreso") "Ingreso" else mov.categoria,
                                monto     = mov.monto,
                                tipo      = mov.tipo,
                                mesNombre = "${MESES[mov.mes]} ${mov.anio}",
                                onClick   = { onMovimientoClick(mov) }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }

            // ── Categorias ────────────────────────────────────────────────
            item {
                val cats = movimientos.filter { it.tipo == "gasto" }
                    .groupBy { it.categoria }
                    .mapValues { e -> e.value.sumOf { it.monto } }
                    .toList().sortedByDescending { it.second }
                if (cats.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    PanelCard(Modifier.padding(horizontal = 16.dp)) {
                        Text("Por categoria", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(14.dp))
                        MGDivider()
                        cats.forEach { (cat, monto) ->
                            CategoriaBar(cat, monto, resumen.gastos, CatColors[cat] ?: TextHint)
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
                        Row(Modifier.padding(14.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("Evolucion $anioActual", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                LeyendaDot(GreenPos, "Ingreso")
                                LeyendaDot(RedNeg,   "Gasto")
                            }
                        }
                        MGDivider()
                        val maxVal = resumenAnual.maxOfOrNull { maxOf(it.ingresos, it.gastos) } ?: 1.0
                        Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            resumenAnual.forEach { r ->
                                AnualBarGroup(r.ingresos, r.gastos, maxVal, MESES_CORTO[r.mes], r.mes == mesActual) { onSetMes(r.mes) }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun LeyendaDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(RoundedCornerShape(50)).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 10.sp, color = TextHint)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PREVIEWS
// ─────────────────────────────────────────────────────────────────────────────
private val movsMuestra = listOf(
    Movimiento(1,"Sueldo + freelance",1350.0,"ingreso","",         1, 3,2025),
    Movimiento(2,"Supermercado Wong", 180.0,"gasto","Compras",     4, 3,2025),
    Movimiento(3,"Luz del Sur",       120.0,"gasto","Servicios",   9, 3,2025),
    Movimiento(4,"Almuerzo trabajo",  180.0,"gasto","Comida",     15, 3,2025),
    Movimiento(5,"Netflix",            35.0,"gasto","Entretenimiento",20,3,2025),
    Movimiento(6,"Farmacia",           60.0,"gasto","Salud",      22, 3,2025),
)
private val resumenMuestra = ResumenMes(3,2025,1350.0,575.0,775.0, movsMuestra)
private val anualMuestra   = (0..11).map { m ->
    when(m) {
        0 -> ResumenMes(m,2025,980.0, 310.0,670.0, emptyList())
        1 -> ResumenMes(m,2025,1200.0,309.0,891.0, emptyList())
        2 -> ResumenMes(m,2025,1050.0,400.0,650.0, emptyList())
        3 -> ResumenMes(m,2025,1350.0,575.0,775.0, emptyList())
        4 -> ResumenMes(m,2025,900.0, 198.0,702.0, emptyList())
        5 -> ResumenMes(m,2025,1100.0,365.0,735.0, emptyList())
        else -> ResumenMes(m,2025,0.0,0.0,0.0, emptyList())
    }
}

@Preview(name = "Dashboard - Normal", device = Devices.PIXEL_6, showSystemUi = true)
@Composable
fun PreviewDashboardNormal() {
    MisGastosTheme {
        DashboardContent(3,2025,resumenMuestra,movsMuestra,anualMuestra,
            listOf(2024,2025),"todos",{},{},{},{},{},{},{},{})
    }
}

@Preview(name = "Dashboard - Deficit", device = Devices.PIXEL_6, showSystemUi = true)
@Composable
fun PreviewDashboardDeficit() {
    val movs = listOf(
        Movimiento(1,"Sueldo mayo",900.0,"ingreso","", 1,4,2025),
        Movimiento(2,"Mercado",    400.0,"gasto","Compras", 6,4,2025),
        Movimiento(3,"Alquiler",   600.0,"gasto","Servicios",15,4,2025),
    )
    MisGastosTheme {
        DashboardContent(4,2025,ResumenMes(4,2025,900.0,1000.0,-100.0,movs),
            movs,anualMuestra,listOf(2024,2025),"todos",{},{},{},{},{},{},{},{})
    }
}

@Preview(name = "Dashboard - Vacio", device = Devices.PIXEL_6, showSystemUi = true)
@Composable
fun PreviewDashboardVacio() {
    MisGastosTheme {
        DashboardContent(7,2025,ResumenMes(7,2025,0.0,0.0,0.0,emptyList()),
            emptyList(),anualMuestra,listOf(2025),"todos",{},{},{},{},{},{},{},{})
    }
}

@Preview(name = "Dashboard - 2024", device = Devices.PIXEL_6, showSystemUi = true)
@Composable
fun PreviewDashboard2024() {
    val movs2024 = listOf(
        Movimiento(10,"Sueldo diciembre",1500.0,"ingreso","",  1,11,2024),
        Movimiento(11,"Navidad shopping", 350.0,"gasto","Compras",20,11,2024),
    )
    MisGastosTheme {
        DashboardContent(11,2024,ResumenMes(11,2024,1500.0,350.0,1150.0,movs2024),
            movs2024,(0..11).map{ResumenMes(it,2024,0.0,0.0,0.0,emptyList())},
            listOf(2024,2025),"todos",{},{},{},{},{},{},{},{})
    }
}
