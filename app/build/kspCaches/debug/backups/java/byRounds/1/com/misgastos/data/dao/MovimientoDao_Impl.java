package com.misgastos.data.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.misgastos.data.entities.Movimiento;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class MovimientoDao_Impl implements MovimientoDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Movimiento> __insertionAdapterOfMovimiento;

  private final EntityDeletionOrUpdateAdapter<Movimiento> __updateAdapterOfMovimiento;

  private final SharedSQLiteStatement __preparedStmtOfEliminarPorId;

  private final SharedSQLiteStatement __preparedStmtOfEliminarTodo;

  public MovimientoDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMovimiento = new EntityInsertionAdapter<Movimiento>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `movimientos` (`id`,`descripcion`,`monto`,`tipo`,`categoria`,`dia`,`mes`,`anio`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Movimiento entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getDescripcion());
        statement.bindDouble(3, entity.getMonto());
        statement.bindString(4, entity.getTipo());
        statement.bindString(5, entity.getCategoria());
        statement.bindLong(6, entity.getDia());
        statement.bindLong(7, entity.getMes());
        statement.bindLong(8, entity.getAnio());
      }
    };
    this.__updateAdapterOfMovimiento = new EntityDeletionOrUpdateAdapter<Movimiento>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `movimientos` SET `id` = ?,`descripcion` = ?,`monto` = ?,`tipo` = ?,`categoria` = ?,`dia` = ?,`mes` = ?,`anio` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Movimiento entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getDescripcion());
        statement.bindDouble(3, entity.getMonto());
        statement.bindString(4, entity.getTipo());
        statement.bindString(5, entity.getCategoria());
        statement.bindLong(6, entity.getDia());
        statement.bindLong(7, entity.getMes());
        statement.bindLong(8, entity.getAnio());
        statement.bindLong(9, entity.getId());
      }
    };
    this.__preparedStmtOfEliminarPorId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM movimientos WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfEliminarTodo = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM movimientos";
        return _query;
      }
    };
  }

  @Override
  public Object insertar(final Movimiento movimiento,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfMovimiento.insert(movimiento);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object actualizar(final Movimiento movimiento,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfMovimiento.handle(movimiento);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object eliminarPorId(final int id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfEliminarPorId.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfEliminarPorId.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object eliminarTodo(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfEliminarTodo.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfEliminarTodo.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Movimiento>> getByMes(final int mes, final int anio) {
    final String _sql = "SELECT * FROM movimientos WHERE mes = ? AND anio = ? ORDER BY dia DESC, id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, mes);
    _argIndex = 2;
    _statement.bindLong(_argIndex, anio);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"movimientos"}, new Callable<List<Movimiento>>() {
      @Override
      @NonNull
      public List<Movimiento> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDescripcion = CursorUtil.getColumnIndexOrThrow(_cursor, "descripcion");
          final int _cursorIndexOfMonto = CursorUtil.getColumnIndexOrThrow(_cursor, "monto");
          final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
          final int _cursorIndexOfCategoria = CursorUtil.getColumnIndexOrThrow(_cursor, "categoria");
          final int _cursorIndexOfDia = CursorUtil.getColumnIndexOrThrow(_cursor, "dia");
          final int _cursorIndexOfMes = CursorUtil.getColumnIndexOrThrow(_cursor, "mes");
          final int _cursorIndexOfAnio = CursorUtil.getColumnIndexOrThrow(_cursor, "anio");
          final List<Movimiento> _result = new ArrayList<Movimiento>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Movimiento _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpDescripcion;
            _tmpDescripcion = _cursor.getString(_cursorIndexOfDescripcion);
            final double _tmpMonto;
            _tmpMonto = _cursor.getDouble(_cursorIndexOfMonto);
            final String _tmpTipo;
            _tmpTipo = _cursor.getString(_cursorIndexOfTipo);
            final String _tmpCategoria;
            _tmpCategoria = _cursor.getString(_cursorIndexOfCategoria);
            final int _tmpDia;
            _tmpDia = _cursor.getInt(_cursorIndexOfDia);
            final int _tmpMes;
            _tmpMes = _cursor.getInt(_cursorIndexOfMes);
            final int _tmpAnio;
            _tmpAnio = _cursor.getInt(_cursorIndexOfAnio);
            _item = new Movimiento(_tmpId,_tmpDescripcion,_tmpMonto,_tmpTipo,_tmpCategoria,_tmpDia,_tmpMes,_tmpAnio);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<Movimiento>> getByAnio(final int anio) {
    final String _sql = "SELECT * FROM movimientos WHERE anio = ? ORDER BY mes DESC, dia DESC, id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, anio);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"movimientos"}, new Callable<List<Movimiento>>() {
      @Override
      @NonNull
      public List<Movimiento> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDescripcion = CursorUtil.getColumnIndexOrThrow(_cursor, "descripcion");
          final int _cursorIndexOfMonto = CursorUtil.getColumnIndexOrThrow(_cursor, "monto");
          final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
          final int _cursorIndexOfCategoria = CursorUtil.getColumnIndexOrThrow(_cursor, "categoria");
          final int _cursorIndexOfDia = CursorUtil.getColumnIndexOrThrow(_cursor, "dia");
          final int _cursorIndexOfMes = CursorUtil.getColumnIndexOrThrow(_cursor, "mes");
          final int _cursorIndexOfAnio = CursorUtil.getColumnIndexOrThrow(_cursor, "anio");
          final List<Movimiento> _result = new ArrayList<Movimiento>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Movimiento _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpDescripcion;
            _tmpDescripcion = _cursor.getString(_cursorIndexOfDescripcion);
            final double _tmpMonto;
            _tmpMonto = _cursor.getDouble(_cursorIndexOfMonto);
            final String _tmpTipo;
            _tmpTipo = _cursor.getString(_cursorIndexOfTipo);
            final String _tmpCategoria;
            _tmpCategoria = _cursor.getString(_cursorIndexOfCategoria);
            final int _tmpDia;
            _tmpDia = _cursor.getInt(_cursorIndexOfDia);
            final int _tmpMes;
            _tmpMes = _cursor.getInt(_cursorIndexOfMes);
            final int _tmpAnio;
            _tmpAnio = _cursor.getInt(_cursorIndexOfAnio);
            _item = new Movimiento(_tmpId,_tmpDescripcion,_tmpMonto,_tmpTipo,_tmpCategoria,_tmpDia,_tmpMes,_tmpAnio);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<Movimiento>> getByRango(final int anioDesde, final int mesDesde,
      final int diaDesde, final int anioHasta, final int mesHasta, final int diaHasta) {
    final String _sql = "\n"
            + "        SELECT * FROM movimientos \n"
            + "        WHERE (anio > ? OR (anio = ? AND mes > ?) OR (anio = ? AND mes = ? AND dia >= ?))\n"
            + "          AND (anio < ? OR (anio = ? AND mes < ?) OR (anio = ? AND mes = ? AND dia <= ?))\n"
            + "        ORDER BY anio DESC, mes DESC, dia DESC, id DESC\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 12);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, anioDesde);
    _argIndex = 2;
    _statement.bindLong(_argIndex, anioDesde);
    _argIndex = 3;
    _statement.bindLong(_argIndex, mesDesde);
    _argIndex = 4;
    _statement.bindLong(_argIndex, anioDesde);
    _argIndex = 5;
    _statement.bindLong(_argIndex, mesDesde);
    _argIndex = 6;
    _statement.bindLong(_argIndex, diaDesde);
    _argIndex = 7;
    _statement.bindLong(_argIndex, anioHasta);
    _argIndex = 8;
    _statement.bindLong(_argIndex, anioHasta);
    _argIndex = 9;
    _statement.bindLong(_argIndex, mesHasta);
    _argIndex = 10;
    _statement.bindLong(_argIndex, anioHasta);
    _argIndex = 11;
    _statement.bindLong(_argIndex, mesHasta);
    _argIndex = 12;
    _statement.bindLong(_argIndex, diaHasta);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"movimientos"}, new Callable<List<Movimiento>>() {
      @Override
      @NonNull
      public List<Movimiento> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDescripcion = CursorUtil.getColumnIndexOrThrow(_cursor, "descripcion");
          final int _cursorIndexOfMonto = CursorUtil.getColumnIndexOrThrow(_cursor, "monto");
          final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
          final int _cursorIndexOfCategoria = CursorUtil.getColumnIndexOrThrow(_cursor, "categoria");
          final int _cursorIndexOfDia = CursorUtil.getColumnIndexOrThrow(_cursor, "dia");
          final int _cursorIndexOfMes = CursorUtil.getColumnIndexOrThrow(_cursor, "mes");
          final int _cursorIndexOfAnio = CursorUtil.getColumnIndexOrThrow(_cursor, "anio");
          final List<Movimiento> _result = new ArrayList<Movimiento>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Movimiento _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpDescripcion;
            _tmpDescripcion = _cursor.getString(_cursorIndexOfDescripcion);
            final double _tmpMonto;
            _tmpMonto = _cursor.getDouble(_cursorIndexOfMonto);
            final String _tmpTipo;
            _tmpTipo = _cursor.getString(_cursorIndexOfTipo);
            final String _tmpCategoria;
            _tmpCategoria = _cursor.getString(_cursorIndexOfCategoria);
            final int _tmpDia;
            _tmpDia = _cursor.getInt(_cursorIndexOfDia);
            final int _tmpMes;
            _tmpMes = _cursor.getInt(_cursorIndexOfMes);
            final int _tmpAnio;
            _tmpAnio = _cursor.getInt(_cursorIndexOfAnio);
            _item = new Movimiento(_tmpId,_tmpDescripcion,_tmpMonto,_tmpTipo,_tmpCategoria,_tmpDia,_tmpMes,_tmpAnio);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<Integer>> getAniosConDatos() {
    final String _sql = "SELECT DISTINCT anio FROM movimientos ORDER BY anio";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"movimientos"}, new Callable<List<Integer>>() {
      @Override
      @NonNull
      public List<Integer> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final List<Integer> _result = new ArrayList<Integer>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Integer _item;
            _item = _cursor.getInt(0);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
