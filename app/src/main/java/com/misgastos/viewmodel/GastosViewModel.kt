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
    val mes: Int,
    val anio: Int,
    val ingresos: Double,
    val gastos: Double,
    val saldo: Double,
    val movimientos: List<Movimiento>
)

class GastosViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).movimientoDao()

    // Año y mes actuales por defecto = hoy
    private val hoy = Calendar.getInstance()
    private val _anioActual = MutableStateFlow(hoy.get(Calendar.YEAR))
    private val _mesActual  = MutableStateFlow(hoy.get(Calendar.MONTH))

    val anioActual: StateFlow<Int> = _anioActual.asStateFlow()
    val mesActual:  StateFlow<Int> = _mesActual.asStateFlow()

    // Años disponibles (los que tienen datos + año actual)
    val aniosDisponibles: StateFlow<List<Int>> = dao.getAniosConDatos()
        .map { lista ->
            val anioHoy = hoy.get(Calendar.YEAR)
            (lista + anioHoy).distinct().sorted()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf(hoy.get(Calendar.YEAR)))

    // Movimientos del mes/año activo
    val movimientosMesActual: StateFlow<List<Movimiento>> =
        combine(_mesActual, _anioActual) { mes, anio -> Pair(mes, anio) }
            .flatMapLatest { (mes, anio) -> dao.getByMes(mes, anio) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Todos los movimientos del año activo
    val todosMovimientos: StateFlow<List<Movimiento>> = _anioActual
        .flatMapLatest { anio -> dao.getByAnio(anio) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Resumen del mes activo
    val resumenMesActual: StateFlow<ResumenMes> = movimientosMesActual
        .map { lista ->
            val ing = lista.filter { it.tipo == "ingreso" }.sumOf { it.monto }
            val gas = lista.filter { it.tipo == "gasto"   }.sumOf { it.monto }
            ResumenMes(_mesActual.value, _anioActual.value, ing, gas, ing - gas, lista)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),
            ResumenMes(_mesActual.value, _anioActual.value, 0.0, 0.0, 0.0, emptyList()))

    // Resumen de los 12 meses del año activo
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

    // Navegación mes
    fun setMes(mes: Int)  { _mesActual.value = mes }
    fun prevMes() {
        if (_mesActual.value > 0) {
            _mesActual.value--
        } else {
            // Retrocede al año anterior
            _anioActual.value--
            _mesActual.value = 11
        }
    }
    fun nextMes() {
        if (_mesActual.value < 11) {
            _mesActual.value++
        } else {
            // Avanza al año siguiente
            _anioActual.value++
            _mesActual.value = 0
        }
    }

    // Navegación año
    fun setAnio(anio: Int) { _anioActual.value = anio }
    fun prevAnio() { _anioActual.value-- }
    fun nextAnio() { _anioActual.value++ }

    // CRUD
    fun guardar(movimiento: Movimiento) = viewModelScope.launch {
        if (movimiento.id == 0) dao.insertar(movimiento)
        else                    dao.actualizar(movimiento)
    }
    fun eliminar(id: Int) = viewModelScope.launch { dao.eliminarPorId(id) }
}
