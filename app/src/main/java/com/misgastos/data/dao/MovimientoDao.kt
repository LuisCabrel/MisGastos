package com.misgastos.data.dao

import androidx.room.*
import com.misgastos.data.entities.Movimiento
import kotlinx.coroutines.flow.Flow

@Dao
interface MovimientoDao {

    @Query("SELECT * FROM movimientos WHERE mes = :mes AND anio = :anio ORDER BY dia DESC, id DESC")
    fun getByMes(mes: Int, anio: Int): Flow<List<Movimiento>>

    @Query("SELECT * FROM movimientos WHERE anio = :anio ORDER BY mes DESC, dia DESC, id DESC")
    fun getByAnio(anio: Int): Flow<List<Movimiento>>

    @Query("""
        SELECT * FROM movimientos 
        WHERE (anio > :anioDesde OR (anio = :anioDesde AND mes > :mesDesde) OR (anio = :anioDesde AND mes = :mesDesde AND dia >= :diaDesde))
          AND (anio < :anioHasta OR (anio = :anioHasta AND mes < :mesHasta) OR (anio = :anioHasta AND mes = :mesHasta AND dia <= :diaHasta))
        ORDER BY anio DESC, mes DESC, dia DESC, id DESC
    """)
    fun getByRango(
        anioDesde: Int, mesDesde: Int, diaDesde: Int,
        anioHasta: Int, mesHasta: Int, diaHasta: Int
    ): Flow<List<Movimiento>>

    @Query("SELECT DISTINCT anio FROM movimientos ORDER BY anio")
    fun getAniosConDatos(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(movimiento: Movimiento)

    @Update
    suspend fun actualizar(movimiento: Movimiento)

    @Query("DELETE FROM movimientos WHERE id = :id")
    suspend fun eliminarPorId(id: Int)

    @Query("DELETE FROM movimientos")
    suspend fun eliminarTodo()
}
