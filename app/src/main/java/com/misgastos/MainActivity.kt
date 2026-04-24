package com.misgastos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.misgastos.ui.screens.DashboardScreen
import com.misgastos.ui.screens.HistorialScreen
import com.misgastos.ui.theme.*
import com.misgastos.viewmodel.GastosViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MisGastosTheme {
                MisGastosApp()
            }
        }
    }
}

data class TabItem(val icon: ImageVector, val label: String)

@Composable
fun MisGastosApp() {
    val vm: GastosViewModel = viewModel()
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = listOf(
        TabItem(Icons.Default.Home,      "Dashboard"),
        TabItem(Icons.Default.DateRange, "Historial"),
    )

    Scaffold(
        containerColor = BgDark,
        bottomBar = {
            NavigationBar(
                containerColor = Surface1,
                tonalElevation = 0.dp,
                modifier       = Modifier
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .border(
                        BorderStroke(1.dp, BorderLight),
                        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    )
            ) {
                tabs.forEachIndexed { idx, tab ->
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick  = { selectedTab = idx },
                        icon     = {
                            Icon(
                                tab.icon,
                                contentDescription = tab.label,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label  = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = AccentLight,
                            selectedTextColor   = AccentLight,
                            indicatorColor      = AccentBg,
                            unselectedIconColor = TextHint,
                            unselectedTextColor = TextHint,
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> DashboardScreen(vm)
                1 -> HistorialScreen(vm)
            }
        }
    }
}
