package com.misgastos.data.dao

import androidx.room.*
import com.misgastos.data.entities.Movimiento
import kotlinx.coroutines.flow.Flow

@Dao
interface MovimientoDao {

    @Query("SELECT * FROM movimientos WHERE mes = :mes AND anio = :anio ORDER BY id DESC")
    fun getByMes(mes: Int, anio: Int): Flow<List<Movimiento>>

    @Query("SELECT * FROM movimientos WHERE anio = :anio ORDER BY mes DESC, id DESC")
    fun getByAnio(anio: Int): Flow<List<Movimiento>>

    @Query("SELECT DISTINCT anio FROM movimientos ORDER BY anio")
    fun getAniosConDatos(): Flow<List<Int>>

    @Query("SELECT DISTINCT mes FROM movimientos WHERE anio = :anio ORDER BY mes")
    fun getMesesConDatos(anio: Int): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(movimiento: Movimiento)

    @Update
    suspend fun actualizar(movimiento: Movimiento)

    @Query("DELETE FROM movimientos WHERE id = :id")
    suspend fun eliminarPorId(id: Int)
}
