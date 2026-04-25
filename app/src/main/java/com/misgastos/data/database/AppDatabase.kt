package com.misgastos.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.misgastos.data.dao.MovimientoDao
import com.misgastos.data.entities.Movimiento
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

@Database(entities = [Movimiento::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun movimientoDao(): MovimientoDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "misgastos.db"
                )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            INSTANCE?.movimientoDao()?.let { dao ->
                                // Seed con el año actual del dispositivo
                                val anio = Calendar.getInstance().get(Calendar.YEAR)
                                listOf(
                                    // Enero
                                    Movimiento(descripcion="Sueldo enero",       monto=980.0,  tipo="ingreso", categoria="",               mes=0, anio=anio),
                                    Movimiento(descripcion="Supermercado",        monto=120.0,  tipo="gasto",   categoria="Compras",         mes=0, anio=anio),
                                    Movimiento(descripcion="Luz del Sur",         monto=85.0,   tipo="gasto",   categoria="Servicios",       mes=0, anio=anio),
                                    Movimiento(descripcion="Transporte",          monto=60.0,   tipo="gasto",   categoria="Transporte",      mes=0, anio=anio),
                                    // Febrero
                                    Movimiento(descripcion="Sueldo + bono",       monto=1200.0, tipo="ingreso", categoria="",               mes=1, anio=anio),
                                    Movimiento(descripcion="Mercado",             monto=150.0,  tipo="gasto",   categoria="Compras",         mes=1, anio=anio),
                                    Movimiento(descripcion="Internet",            monto=89.0,   tipo="gasto",   categoria="Servicios",       mes=1, anio=anio),
                                    Movimiento(descripcion="Cine",               monto=40.0,   tipo="gasto",   categoria="Entretenimiento", mes=1, anio=anio),
                                    // Marzo
                                    Movimiento(descripcion="Sueldo marzo",        monto=1050.0, tipo="ingreso", categoria="",               mes=2, anio=anio),
                                    Movimiento(descripcion="Wong",               monto=200.0,  tipo="gasto",   categoria="Compras",         mes=2, anio=anio),
                                    Movimiento(descripcion="Claro",              monto=75.0,   tipo="gasto",   categoria="Servicios",       mes=2, anio=anio),
                                    Movimiento(descripcion="Restaurante",        monto=90.0,   tipo="gasto",   categoria="Comida",          mes=2, anio=anio),
                                    // Abril
                                    Movimiento(descripcion="Sueldo + freelance", monto=1350.0, tipo="ingreso", categoria="",               mes=3, anio=anio),
                                    Movimiento(descripcion="Supermercado Wong",  monto=180.0,  tipo="gasto",   categoria="Compras",         mes=3, anio=anio),
                                    Movimiento(descripcion="Luz del Sur",        monto=120.0,  tipo="gasto",   categoria="Servicios",       mes=3, anio=anio),
                                    Movimiento(descripcion="Netflix",            monto=35.0,   tipo="gasto",   categoria="Entretenimiento", mes=3, anio=anio),
                                    Movimiento(descripcion="Farmacia",           monto=60.0,   tipo="gasto",   categoria="Salud",           mes=3, anio=anio),
                                    Movimiento(descripcion="Almuerzo trabajo",   monto=180.0,  tipo="gasto",   categoria="Comida",          mes=3, anio=anio),
                                    // Mayo
                                    Movimiento(descripcion="Sueldo mayo",        monto=900.0,  tipo="ingreso", categoria="",               mes=4, anio=anio),
                                    Movimiento(descripcion="Mercado",            monto=130.0,  tipo="gasto",   categoria="Compras",         mes=4, anio=anio),
                                    Movimiento(descripcion="Agua",               monto=28.0,   tipo="gasto",   categoria="Servicios",       mes=4, anio=anio),
                                    // Junio
                                    Movimiento(descripcion="Sueldo junio",       monto=1100.0, tipo="ingreso", categoria="",               mes=5, anio=anio),
                                    Movimiento(descripcion="Plaza Vea",          monto=160.0,  tipo="gasto",   categoria="Compras",         mes=5, anio=anio),
                                    Movimiento(descripcion="Internet + TV",      monto=110.0,  tipo="gasto",   categoria="Servicios",       mes=5, anio=anio),
                                    Movimiento(descripcion="Comida",             monto=95.0,   tipo="gasto",   categoria="Comida",          mes=5, anio=anio),
                                ).forEach { dao.insertar(it) }
                            }
                        }
                    }
                })
                .build()
                .also { INSTANCE = it }
            }
    }
}
