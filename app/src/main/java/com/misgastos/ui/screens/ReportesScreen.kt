package com.misgastos.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.misgastos.data.entities.Movimiento
import com.misgastos.ui.components.*
import com.misgastos.ui.theme.*
import com.misgastos.viewmodel.FechaFiltro
import com.misgastos.viewmodel.GastosViewModel

@Composable
fun ReportesScreen(vm: GastosViewModel) {
    val movimientos  by vm.movimientosPorRango.collectAsState()
    val fechaDesde   by vm.fechaDesde.collectAsState()
    val fechaHasta   by vm.fechaHasta.collectAsState()

    ReportesContent(
        movimientos  = movimientos,
        fechaDesde   = fechaDesde,
        fechaHasta   = fechaHasta,
        onDesdeChange = { d, m, a -> vm.setFechaDesde(FechaFiltro(d, m, a)) },
        onHastaChange = { d, m, a -> vm.setFechaHasta(FechaFiltro(d, m, a)) }
    )
}

@Composable
fun ReportesContent(
    movimientos: List<Movimiento>,
    fechaDesde: FechaFiltro,
    fechaHasta: FechaFiltro,
    onDesdeChange: (Int, Int, Int) -> Unit,
    onHastaChange: (Int, Int, Int) -> Unit
) {
    val ingresos   = movimientos.filter { it.tipo == "ingreso" }.sumOf { it.monto }
    val gastos     = movimientos.filter { it.tipo == "gasto"   }.sumOf { it.monto }
    val saldo      = ingresos - gastos
    val cats       = movimientos.filter { it.tipo == "gasto" }
        .groupBy { it.categoria }
        .mapValues { e -> e.value.sumOf { it.monto } }
        .toList().sortedByDescending { it.second }

    LazyColumn(
        modifier       = Modifier.fillMaxSize().background(BgDark),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Column(Modifier.padding(16.dp)) {
                Text("Reportes", style = MaterialTheme.typography.headlineMedium)
                Text("Filtra por rango de fechas", style = MaterialTheme.typography.bodyMedium)
            }
        }

        // Selectores de rango
        item {
            PanelCard(Modifier.padding(horizontal = 16.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text("RANGO DE FECHAS", style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(10.dp))
                    FechaButton("DESDE", fechaDesde.dia, fechaDesde.mes, fechaDesde.anio) { d, m, a -> onDesdeChange(d, m, a) }
                    Spacer(Modifier.height(10.dp))
                    FechaButton("HASTA", fechaHasta.dia, fechaHasta.mes, fechaHasta.anio) { d, m, a -> onHastaChange(d, m, a) }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // Resumen del rango
        item {
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ResumenCard("Ingresos", "S/ ${"%.2f".format(ingresos)}", "${movimientos.count{it.tipo=="ingreso"}} mov.", GreenPos, "💰", Modifier.weight(1f))
                ResumenCard("Gastos",   "S/ ${"%.2f".format(gastos)}",  "${movimientos.count{it.tipo=="gasto"}} mov.",   RedNeg,  "💸", Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            PanelCard(Modifier.padding(horizontal = 16.dp)) {
                Row(Modifier.padding(14.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically) {
                    Text("Saldo del periodo", style = MaterialTheme.typography.bodyMedium)
                    Text("S/ ${"%.2f".format(saldo)}",
                        fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold, fontSize = 16.sp,
                        color = if (saldo >= 0) GreenPos else RedNeg)
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // Categorias
        if (cats.isNotEmpty()) {
            item {
                PanelCard(Modifier.padding(horizontal = 16.dp)) {
                    Text("Por categoria", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(14.dp))
                    MGDivider()
                    cats.forEach { (cat, monto) ->
                        CategoriaBar(cat, monto, gastos, CatColors[cat] ?: TextHint)
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        // Lista de movimientos del rango
        item {
            PanelCard(Modifier.padding(horizontal = 16.dp)) {
                Text("Movimientos del periodo", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(14.dp))
                MGDivider()
                if (movimientos.isEmpty()) {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📭", fontSize = 28.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Sin movimientos en este rango", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        items(movimientos, key = { it.id }) { mov ->
            Box(Modifier.padding(horizontal = 16.dp)) {
                PanelCard {
                    MovimientoItem(
                        icon      = if (mov.tipo == "ingreso") "💰" else CatIcons[mov.categoria] ?: "📦",
                        nombre    = mov.descripcion,
                        categoria = if (mov.tipo == "ingreso") "Ingreso" else mov.categoria,
                        monto     = mov.monto,
                        tipo      = mov.tipo,
                        mesNombre = "${mov.dia.toString().padStart(2,'0')} ${MESES_CORTO[mov.mes]} ${mov.anio}",
                        onClick   = {}
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Preview(name = "Reportes", device = Devices.PIXEL_6, showSystemUi = true)
@Composable
fun PreviewReportes() {
    val movs = listOf(
        Movimiento(1,"Sueldo + freelance",1350.0,"ingreso","",1,3,2025),
        Movimiento(2,"Supermercado Wong", 180.0,"gasto","Compras",4,3,2025),
        Movimiento(3,"Luz del Sur",       120.0,"gasto","Servicios",9,3,2025),
        Movimiento(4,"Netflix",            35.0,"gasto","Entretenimiento",15,3,2025),
        Movimiento(5,"Farmacia",           60.0,"gasto","Salud",22,3,2025),
    )
    MisGastosTheme {
        ReportesContent(
            movimientos   = movs,
            fechaDesde    = FechaFiltro(1, 0, 2025),
            fechaHasta    = FechaFiltro(30, 3, 2025),
            onDesdeChange = { _, _, _ -> },
            onHastaChange = { _, _, _ -> }
        )
    }
}
