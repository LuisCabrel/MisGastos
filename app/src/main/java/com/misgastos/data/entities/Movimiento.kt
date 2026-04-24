package com.misgastos.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movimientos")
data class Movimiento(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val descripcion: String,
    val monto: Double,
    val tipo: String,       // "ingreso" | "gasto"
    val categoria: String,  // vacío para ingresos
    val mes: Int,           // 0=Enero … 11=Diciembre
    val anio: Int = 2025
)
