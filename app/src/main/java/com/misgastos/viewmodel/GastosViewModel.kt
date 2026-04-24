package com.misgastos.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.misgastos.data.database.AppDatabase
import com.misgastos.data.entities.Movimiento
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ResumenMes(
    val mes: Int,
    val anio: Int,
    val ingresos: Double,
    val gastos: Double,
    val saldo: Double,
    val movimientos: List<Movimiento>
)

class GastosViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).movimientoDao()
    val anio = 2025

    private val _mesActual = MutableStateFlow(3)
    val mesActual: StateFlow<Int> = _mesActual.asStateFlow()

    val movimientosMesActual: StateFlow<List<Movimiento>> = _mesActual
        .flatMapLatest { mes -> dao.getByMes(mes, anio) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todosMovimientos: StateFlow<List<Movimiento>> = dao.getByAnio(anio)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val resumenMesActual: StateFlow<ResumenMes> = movimientosMesActual
        .map { lista ->
            val ingresos = lista.filter { it.tipo == "ingreso" }.sumOf { it.monto }
            val gastos   = lista.filter { it.tipo == "gasto"   }.sumOf { it.monto }
            ResumenMes(_mesActual.value, anio, ingresos, gastos, ingresos - gastos, lista)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),
            ResumenMes(3, anio, 0.0, 0.0, 0.0, emptyList()))

    val resumenAnual: StateFlow<List<ResumenMes>> = todosMovimientos
        .map { lista ->
            (0..11).map { mes ->
                val del      = lista.filter { it.mes == mes }
                val ingresos = del.filter { it.tipo == "ingreso" }.sumOf { it.monto }
                val gastos   = del.filter { it.tipo == "gasto"   }.sumOf { it.monto }
                ResumenMes(mes, anio, ingresos, gastos, ingresos - gastos, del)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setMes(mes: Int)  { _mesActual.value = mes }
    fun prevMes()         { if (_mesActual.value > 0)  _mesActual.value-- }
    fun nextMes()         { if (_mesActual.value < 11) _mesActual.value++ }

    fun guardar(movimiento: Movimiento) = viewModelScope.launch {
        if (movimiento.id == 0) dao.insertar(movimiento)
        else                    dao.actualizar(movimiento)
    }

    fun eliminar(id: Int) = viewModelScope.launch { dao.eliminarPorId(id) }
}
