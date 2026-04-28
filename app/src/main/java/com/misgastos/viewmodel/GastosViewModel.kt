package com.misgastos.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.misgastos.data.database.AppDatabase
import com.misgastos.data.entities.Movimiento
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

data class ResumenMes(
    val mes: Int, val anio: Int,
    val ingresos: Double, val gastos: Double, val saldo: Double,
    val movimientos: List<Movimiento>
)

data class FechaFiltro(val dia: Int, val mes: Int, val anio: Int) {
    fun toComparable() = anio * 10000 + mes * 100 + dia
}

class GastosViewModel(application: Application) : AndroidViewModel(application) {

    private val dao   = AppDatabase.getInstance(application).movimientoDao()
    private val hoy   = Calendar.getInstance()
    val anioHoy       = hoy.get(Calendar.YEAR)
    val mesHoy        = hoy.get(Calendar.MONTH)
    val diaHoy        = hoy.get(Calendar.DAY_OF_MONTH)

    private val _anioActual = MutableStateFlow(anioHoy)
    private val _mesActual  = MutableStateFlow(mesHoy)
    val anioActual: StateFlow<Int> = _anioActual.asStateFlow()
    val mesActual:  StateFlow<Int> = _mesActual.asStateFlow()

    // Rango de fechas para reportes
    private val _fechaDesde = MutableStateFlow(FechaFiltro(1, 0, anioHoy))
    private val _fechaHasta = MutableStateFlow(FechaFiltro(diaHoy, mesHoy, anioHoy))
    val fechaDesde: StateFlow<FechaFiltro> = _fechaDesde.asStateFlow()
    val fechaHasta: StateFlow<FechaFiltro> = _fechaHasta.asStateFlow()

    val aniosDisponibles: StateFlow<List<Int>> = dao.getAniosConDatos()
        .map { lista -> (lista + anioHoy).distinct().sorted() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf(anioHoy))

    val movimientosMesActual: StateFlow<List<Movimiento>> =
        combine(_mesActual, _anioActual) { m, a -> Pair(m, a) }
            .flatMapLatest { (mes, anio) -> dao.getByMes(mes, anio) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todosMovimientos: StateFlow<List<Movimiento>> = _anioActual
        .flatMapLatest { dao.getByAnio(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Movimientos filtrados por rango de fechas
    val movimientosPorRango: StateFlow<List<Movimiento>> =
        combine(_fechaDesde, _fechaHasta) { desde, hasta -> Pair(desde, hasta) }
            .flatMapLatest { (desde, hasta) ->
                dao.getByRango(
                    desde.anio, desde.mes, desde.dia,
                    hasta.anio, hasta.mes, hasta.dia
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val resumenMesActual: StateFlow<ResumenMes> = movimientosMesActual
        .map { lista ->
            val ing = lista.filter { it.tipo == "ingreso" }.sumOf { it.monto }
            val gas = lista.filter { it.tipo == "gasto"   }.sumOf { it.monto }
            ResumenMes(_mesActual.value, _anioActual.value, ing, gas, ing - gas, lista)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),
            ResumenMes(mesHoy, anioHoy, 0.0, 0.0, 0.0, emptyList()))

    val resumenAnual: StateFlow<List<ResumenMes>> = todosMovimientos
        .map { lista ->
            (0..11).map { mes ->
                val del = lista.filter { it.mes == mes }
                val ing = del.filter { it.tipo == "ingreso" }.sumOf { it.monto }
                val gas = del.filter { it.tipo == "gasto"   }.sumOf { it.monto }
                ResumenMes(mes, _anioActual.value, ing, gas, ing - gas, del)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Navegación
    fun setMes(mes: Int)   { _mesActual.value  = mes  }
    fun setAnio(anio: Int) { _anioActual.value = anio }
    fun prevMes() {
        if (_mesActual.value > 0) _mesActual.value--
        else { _anioActual.value--; _mesActual.value = 11 }
    }
    fun nextMes() {
        if (_mesActual.value < 11) _mesActual.value++
        else { _anioActual.value++; _mesActual.value = 0 }
    }
    fun prevAnio() { _anioActual.value-- }
    fun nextAnio() { _anioActual.value++ }

    // Rango
    fun setFechaDesde(f: FechaFiltro) { _fechaDesde.value = f }
    fun setFechaHasta(f: FechaFiltro) { _fechaHasta.value = f }

    // CRUD
    fun guardar(m: Movimiento) = viewModelScope.launch {
        if (m.id == 0) dao.insertar(m) else dao.actualizar(m)
    }
    fun eliminar(id: Int) = viewModelScope.launch { dao.eliminarPorId(id) }

    // Limpiar toda la base de datos
    fun limpiarTodo() = viewModelScope.launch { dao.eliminarTodo() }
}
