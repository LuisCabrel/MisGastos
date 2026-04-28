package com.misgastos.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.misgastos.ui.components.MGDivider
import com.misgastos.ui.components.PanelCard
import com.misgastos.ui.theme.*
import com.misgastos.viewmodel.GastosViewModel

@Composable
fun ConfiguracionScreen(vm: GastosViewModel) {
    var showConfirmLimpiar by remember { mutableStateOf(false) }

    ConfiguracionContent(
        onLimpiarClick = { showConfirmLimpiar = true }
    )

    // Dialogo de confirmacion para limpiar BD
    if (showConfirmLimpiar) {
        AlertDialog(
            onDismissRequest = { showConfirmLimpiar = false },
            containerColor   = Surface1,
            shape            = RoundedCornerShape(20.dp),
            icon = {
                Text("⚠️", fontSize = 32.sp)
            },
            title = {
                Text("Limpiar base de datos",
                    style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            },
            text = {
                Text(
                    "Se eliminaran TODOS los movimientos, ingresos y gastos registrados.\n\nEsta accion no se puede deshacer.",
                    style = MaterialTheme.typography.bodyMedium, color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = { vm.limpiarTodo(); showConfirmLimpiar = false },
                    colors  = ButtonDefaults.buttonColors(containerColor = RedNeg),
                    shape   = RoundedCornerShape(10.dp)
                ) { Text("Si, eliminar todo", color = androidx.compose.ui.graphics.Color.White) }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showConfirmLimpiar = false },
                    shape   = RoundedCornerShape(10.dp),
                    border  = BorderStroke(1.dp, BorderMid)
                ) { Text("Cancelar", color = TextSecondary) }
            }
        )
    }
}

@Composable
fun ConfiguracionContent(onLimpiarClick: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(BgDark).verticalScroll(rememberScrollState())
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Configuracion", style = MaterialTheme.typography.headlineMedium)
            Text("Ajustes de la aplicacion", style = MaterialTheme.typography.bodyMedium)
        }

        // Info de la app
        PanelCard(Modifier.padding(horizontal = 16.dp)) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
                            .background(AccentBg),
                        contentAlignment = Alignment.Center
                    ) { Text("MG", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AccentLight) }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("MisGastos", style = MaterialTheme.typography.titleMedium)
                        Text("v1.0 — Control de gastos personales", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        // Datos
        SectionLabel("Datos")
        PanelCard(Modifier.padding(horizontal = 16.dp)) {
            SettingsItem(
                icon    = Icons.Default.Delete,
                iconBg  = RedBg,
                iconColor = RedNeg,
                title   = "Limpiar base de datos",
                sub     = "Elimina todos los movimientos registrados",
                onClick = onLimpiarClick
            )
        }

        Spacer(Modifier.height(16.dp))

        // Acerca de
        SectionLabel("Acerca de")
        PanelCard(Modifier.padding(horizontal = 16.dp)) {
            SettingsItem(
                icon      = Icons.Default.Info,
                iconBg    = AccentBg,
                iconColor = AccentLight,
                title     = "Almacenamiento",
                sub       = "Los datos se guardan localmente en el dispositivo"
            )
            MGDivider()
            SettingsItem(
                icon      = Icons.Default.DateRange,
                iconBg    = GreenBg,
                iconColor = GreenPos,
                title     = "Anos disponibles",
                sub       = "Se crean automaticamente al agregar movimientos de cualquier ano"
            )
            MGDivider()
            SettingsItem(
                icon      = Icons.Default.Star,
                iconBg    = YellowBg,
                iconColor = YellowWarn,
                title     = "Categorias disponibles",
                sub       = "Compras, Comida, Servicios, Transporte, Salud, Entretenimiento, Educacion, Ropa, Otro"
            )
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun SectionLabel(label: String) {
    Text(
        label.uppercase(),
        style    = MaterialTheme.typography.labelSmall,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    iconBg: androidx.compose.ui.graphics.Color,
    iconColor: androidx.compose.ui.graphics.Color,
    title: String,
    sub: String,
    onClick: (() -> Unit)? = null
) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(9.dp)).background(iconBg),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = iconColor, modifier = Modifier.size(18.dp)) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(sub,   style = MaterialTheme.typography.bodySmall)
        }
        if (onClick != null) {
            Icon(Icons.Default.KeyboardArrowRight, null, tint = TextHint, modifier = Modifier.size(18.dp))
        }
    }
}

@Preview(name = "Configuracion", device = Devices.PIXEL_6, showSystemUi = true)
@Composable
fun PreviewConfiguracion() {
    MisGastosTheme {
        ConfiguracionContent(onLimpiarClick = {})
    }
}
