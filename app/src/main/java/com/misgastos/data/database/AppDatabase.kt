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

@Database(entities = [Movimiento::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun movimientoDao(): MovimientoDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext, AppDatabase::class.java, "misgastos.db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            INSTANCE?.movimientoDao()?.let { dao ->
                                val anio = Calendar.getInstance().get(Calendar.YEAR)
                                listOf(
                                    Movimiento(descripcion="Sueldo enero",       monto=980.0,  tipo="ingreso", categoria="",               dia=1,  mes=0, anio=anio),
                                    Movimiento(descripcion="Supermercado",        monto=120.0,  tipo="gasto",   categoria="Compras",         dia=5,  mes=0, anio=anio),
                                    Movimiento(descripcion="Luz del Sur",         monto=85.0,   tipo="gasto",   categoria="Servicios",       dia=10, mes=0, anio=anio),
                                    Movimiento(descripcion="Transporte",          monto=60.0,   tipo="gasto",   categoria="Transporte",      dia=15, mes=0, anio=anio),
                                    Movimiento(descripcion="Sueldo + bono",       monto=1200.0, tipo="ingreso", categoria="",               dia=1,  mes=1, anio=anio),
                                    Movimiento(descripcion="Mercado",             monto=150.0,  tipo="gasto",   categoria="Compras",         dia=3,  mes=1, anio=anio),
                                    Movimiento(descripcion="Internet",            monto=89.0,   tipo="gasto",   categoria="Servicios",       dia=7,  mes=1, anio=anio),
                                    Movimiento(descripcion="Cine",                monto=40.0,   tipo="gasto",   categoria="Entretenimiento", dia=20, mes=1, anio=anio),
                                    Movimiento(descripcion="Sueldo marzo",        monto=1050.0, tipo="ingreso", categoria="",               dia=1,  mes=2, anio=anio),
                                    Movimiento(descripcion="Wong",                monto=200.0,  tipo="gasto",   categoria="Compras",         dia=8,  mes=2, anio=anio),
                                    Movimiento(descripcion="Claro",               monto=75.0,   tipo="gasto",   categoria="Servicios",       dia=12, mes=2, anio=anio),
                                    Movimiento(descripcion="Restaurante",         monto=90.0,   tipo="gasto",   categoria="Comida",          dia=18, mes=2, anio=anio),
                                    Movimiento(descripcion="Sueldo + freelance",  monto=1350.0, tipo="ingreso", categoria="",               dia=1,  mes=3, anio=anio),
                                    Movimiento(descripcion="Supermercado Wong",   monto=180.0,  tipo="gasto",   categoria="Compras",         dia=4,  mes=3, anio=anio),
                                    Movimiento(descripcion="Luz del Sur",         monto=120.0,  tipo="gasto",   categoria="Servicios",       dia=9,  mes=3, anio=anio),
                                    Movimiento(descripcion="Netflix",             monto=35.0,   tipo="gasto",   categoria="Entretenimiento", dia=15, mes=3, anio=anio),
                                    Movimiento(descripcion="Farmacia",            monto=60.0,   tipo="gasto",   categoria="Salud",           dia=22, mes=3, anio=anio),
                                    Movimiento(descripcion="Almuerzo trabajo",    monto=180.0,  tipo="gasto",   categoria="Comida",          dia=28, mes=3, anio=anio),
                                    Movimiento(descripcion="Sueldo mayo",         monto=900.0,  tipo="ingreso", categoria="",               dia=1,  mes=4, anio=anio),
                                    Movimiento(descripcion="Mercado",             monto=130.0,  tipo="gasto",   categoria="Compras",         dia=6,  mes=4, anio=anio),
                                    Movimiento(descripcion="Agua",                monto=28.0,   tipo="gasto",   categoria="Servicios",       dia=11, mes=4, anio=anio),
                                    Movimiento(descripcion="Sueldo junio",        monto=1100.0, tipo="ingreso", categoria="",               dia=1,  mes=5, anio=anio),
                                    Movimiento(descripcion="Plaza Vea",           monto=160.0,  tipo="gasto",   categoria="Compras",         dia=7,  mes=5, anio=anio),
                                    Movimiento(descripcion="Internet + TV",       monto=110.0,  tipo="gasto",   categoria="Servicios",       dia=14, mes=5, anio=anio),
                                ).forEach { dao.insertar(it) }
                            }
                        }
                    }
                })
                .build().also { INSTANCE = it }
            }
    }
}
