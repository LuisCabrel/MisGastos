package com.misgastos.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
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
fun HistorialScreen(vm: GastosViewModel) {
    val todos            by vm.todosMovimientos.collectAsState()
    val anual            by vm.resumenAnual.collectAsState()
    val mesActual        by vm.mesActual.collectAsState()
    val anioActual       by vm.anioActual.collectAsState()
    val aniosDisponibles by vm.aniosDisponibles.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var editMov    by remember { mutableStateOf<Movimiento?>(null) }
    var filtro     by remember { mutableStateOf("todos") }

    HistorialContent(
        todos            = todos,
        anual            = anual,
        mesActual        = mesActual,
        anioActual       = anioActual,
        aniosDisponibles = aniosDisponibles,
        filtro           = filtro,
        onFiltroChange   = { filtro = it },
        onPrevAnio       = { vm.prevAnio() },
        onNextAnio       = { vm.nextAnio() },
        onAddClick       = { editMov = null; showDialog = true },
        onMovimientoClick = { editMov = it; showDialog = true }
    )

    if (showDialog) {
        MovimientoDialog(
            movimiento       = editMov,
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
fun HistorialContent(
    todos: List<Movimiento>,
    anual: List<ResumenMes>,
    mesActual: Int,
    anioActual: Int,
    aniosDisponibles: List<Int>,
    filtro: String,
    onFiltroChange: (String) -> Unit,
    onPrevAnio: () -> Unit,
    onNextAnio: () -> Unit,
    onAddClick: () -> Unit,
    onMovimientoClick: (Movimiento) -> Unit
) {
    val lista = when (filtro) {
        "ingresos" -> todos.filter { it.tipo == "ingreso" }
        "gastos"   -> todos.filter { it.tipo == "gasto" }
        else       -> todos
    }
    val porMes = lista.groupBy { it.mes }.toSortedMap(compareByDescending { it })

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

            // Encabezado
            item {
                Column(Modifier.padding(16.dp)) {
                    Text("Historial", style = MaterialTheme.typography.headlineMedium)

                    Spacer(Modifier.height(10.dp))

                    // Selector de año
                    Row(Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center) {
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
                }
            }

            // Resumen anual
            item {
                val totalI = anual.sumOf { it.ingresos }
                val totalG = anual.sumOf { it.gastos }
                val totalS = totalI - totalG
                Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ResumenCard("Total ingresos", "S/ ${"%.2f".format(totalI)}", "Año $anioActual", GreenPos, "💰", Modifier.weight(1f))
                    ResumenCard("Total gastos",   "S/ ${"%.2f".format(totalG)}", "Año $anioActual", RedNeg,  "💸", Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                PanelCard(Modifier.padding(horizontal = 16.dp)) {
                    Row(Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Text("Ahorro acumulado $anioActual", style = MaterialTheme.typography.bodyMedium)
                        Text("S/ ${"%.2f".format(totalS)}",
                            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold, fontSize = 16.sp,
                            color = if (totalS >= 0) GreenPos else RedNeg)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // Chips filtro
            item {
                Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("todos","ingresos","gastos").forEach { f ->
                        FilterChip(f.replaceFirstChar { it.uppercase() }, filtro == f) { onFiltroChange(f) }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            if (porMes.isEmpty()) {
                item {
                    PanelCard(Modifier.padding(horizontal = 16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📭", fontSize = 28.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Sin movimientos en $anioActual", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            porMes.forEach { (mes, movs) ->
                val r = anual.getOrNull(mes)

                item(key = "header_${mes}_${anioActual}") {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Text("${MESES[mes]} $anioActual", style = MaterialTheme.typography.titleMedium)
                        val s = r?.saldo ?: 0.0
                        Text("Saldo: S/ ${"%.2f".format(s)}",
                            fontSize = 12.sp, fontFamily = FontFamily.Monospace,
                            color = if (s >= 0) GreenPos else RedNeg, fontWeight = FontWeight.Medium)
                    }
                }

                items(movs, key = { it.id }) { mov ->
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
                item(key = "space_${mes}_${anioActual}") { Spacer(Modifier.height(8.dp)) }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PREVIEWS
// ─────────────────────────────────────────────────────────────────────────────
private val histMovs = listOf(
    Movimiento(1,"Sueldo + freelance",1350.0,"ingreso","",  1, 3,2025),
    Movimiento(2,"Supermercado Wong", 180.0,"gasto","Compras",   4, 3,2025),
    Movimiento(3,"Luz del Sur",       120.0,"gasto","Servicios", 9, 3,2025),
    Movimiento(4,"Sueldo marzo",     1050.0,"ingreso","",  1, 2,2025),
    Movimiento(5,"Wong",              200.0,"gasto","Compras",   8, 2,2025),
    Movimiento(6,"Sueldo + bono",    1200.0,"ingreso","",  1, 1,2025),
    Movimiento(7,"Mercado",           150.0,"gasto","Compras",   3, 1,2025),
    Movimiento(8,"Sueldo enero",      980.0,"ingreso","",  1, 0,2025),
    Movimiento(9,"Supermercado",      120.0,"gasto","Compras",   5, 0,2025),
)
private val histAnual = (0..11).map { m ->
    val movs = histMovs.filter { it.mes == m }
    val i = movs.filter { it.tipo=="ingreso"}.sumOf{it.monto}
    val g = movs.filter { it.tipo=="gasto"  }.sumOf{it.monto}
    ResumenMes(m,2025,i,g,i-g,movs)
}

@Preview(name = "Historial - 2025", device = Devices.PIXEL_6, showSystemUi = true)
@Composable
fun PreviewHistorial2025() {
    MisGastosTheme {
        HistorialContent(
            todos = histMovs, anual = histAnual,
            mesActual = 3, anioActual = 2025,
            aniosDisponibles = listOf(2024,2025),
            filtro = "todos", onFiltroChange = {},
            onPrevAnio = {}, onNextAnio = {},
            onAddClick = {}, onMovimientoClick = {}
        )
    }
}

@Preview(name = "Historial - Solo gastos", device = Devices.PIXEL_6, showSystemUi = true)
@Composable
fun PreviewHistorialGastos() {
    MisGastosTheme {
        HistorialContent(
            todos = histMovs, anual = histAnual,
            mesActual = 3, anioActual = 2025,
            aniosDisponibles = listOf(2024,2025),
            filtro = "gastos", onFiltroChange = {},
            onPrevAnio = {}, onNextAnio = {},
            onAddClick = {}, onMovimientoClick = {}
        )
    }
}

@Preview(name = "Historial - Vacio", device = Devices.PIXEL_6, showSystemUi = true)
@Composable
fun PreviewHistorialVacio() {
    MisGastosTheme {
        HistorialContent(
            todos = emptyList(), anual = (0..11).map{ResumenMes(it,2024,0.0,0.0,0.0,emptyList())},
            mesActual = 0, anioActual = 2024,
            aniosDisponibles = listOf(2024,2025),
            filtro = "todos", onFiltroChange = {},
            onPrevAnio = {}, onNextAnio = {},
            onAddClick = {}, onMovimientoClick = {}
        )
    }
}
