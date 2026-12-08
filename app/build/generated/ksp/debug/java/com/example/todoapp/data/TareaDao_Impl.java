package com.example.todoapp.data;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class TareaDao_Impl implements TareaDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TareaEntity> __insertionAdapterOfTareaEntity;

  private final EntityDeletionOrUpdateAdapter<TareaEntity> __updateAdapterOfTareaEntity;

  private final SharedSQLiteStatement __preparedStmtOfEliminar;

  public TareaDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTareaEntity = new EntityInsertionAdapter<TareaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `tareas` (`id`,`usuarioId`,`titulo`,`prioridad`,`categoria`,`estado`) VALUES (?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TareaEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getUsuarioId());
        statement.bindString(3, entity.getTitulo());
        statement.bindString(4, entity.getPrioridad());
        statement.bindString(5, entity.getCategoria());
        statement.bindString(6, entity.getEstado());
      }
    };
    this.__updateAdapterOfTareaEntity = new EntityDeletionOrUpdateAdapter<TareaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `tareas` SET `id` = ?,`usuarioId` = ?,`titulo` = ?,`prioridad` = ?,`categoria` = ?,`estado` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TareaEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getUsuarioId());
        statement.bindString(3, entity.getTitulo());
        statement.bindString(4, entity.getPrioridad());
        statement.bindString(5, entity.getCategoria());
        statement.bindString(6, entity.getEstado());
        statement.bindString(7, entity.getId());
      }
    };
    this.__preparedStmtOfEliminar = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM tareas WHERE id = ? AND usuarioId = ?";
        return _query;
      }
    };
  }

  @Override
  public void insertTarea(final TareaEntity tarea) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfTareaEntity.insert(tarea);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateTarea(final TareaEntity tarea) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfTareaEntity.handle(tarea);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void eliminar(final String id, final String usuarioId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfEliminar.acquire();
    int _argIndex = 1;
    _stmt.bindString(_argIndex, id);
    _argIndex = 2;
    _stmt.bindString(_argIndex, usuarioId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfEliminar.release(_stmt);
    }
  }

  @Override
  public TareaEntity buscarPorId(final String id, final String usuarioId) {
    final String _sql = "SELECT * FROM tareas WHERE id = ? AND usuarioId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    _argIndex = 2;
    _statement.bindString(_argIndex, usuarioId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfUsuarioId = CursorUtil.getColumnIndexOrThrow(_cursor, "usuarioId");
      final int _cursorIndexOfTitulo = CursorUtil.getColumnIndexOrThrow(_cursor, "titulo");
      final int _cursorIndexOfPrioridad = CursorUtil.getColumnIndexOrThrow(_cursor, "prioridad");
      final int _cursorIndexOfCategoria = CursorUtil.getColumnIndexOrThrow(_cursor, "categoria");
      final int _cursorIndexOfEstado = CursorUtil.getColumnIndexOrThrow(_cursor, "estado");
      final TareaEntity _result;
      if (_cursor.moveToFirst()) {
        final String _tmpId;
        _tmpId = _cursor.getString(_cursorIndexOfId);
        final String _tmpUsuarioId;
        _tmpUsuarioId = _cursor.getString(_cursorIndexOfUsuarioId);
        final String _tmpTitulo;
        _tmpTitulo = _cursor.getString(_cursorIndexOfTitulo);
        final String _tmpPrioridad;
        _tmpPrioridad = _cursor.getString(_cursorIndexOfPrioridad);
        final String _tmpCategoria;
        _tmpCategoria = _cursor.getString(_cursorIndexOfCategoria);
        final String _tmpEstado;
        _tmpEstado = _cursor.getString(_cursorIndexOfEstado);
        _result = new TareaEntity(_tmpId,_tmpUsuarioId,_tmpTitulo,_tmpPrioridad,_tmpCategoria,_tmpEstado);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<TareaEntity> buscar(final String usuarioId, final String texto, final String estado) {
    final String _sql = "SELECT * FROM tareas WHERE usuarioId = ? AND titulo LIKE '%' || ? || '%' AND (? = 'Todos' OR estado = ?) ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 4);
    int _argIndex = 1;
    _statement.bindString(_argIndex, usuarioId);
    _argIndex = 2;
    _statement.bindString(_argIndex, texto);
    _argIndex = 3;
    _statement.bindString(_argIndex, estado);
    _argIndex = 4;
    _statement.bindString(_argIndex, estado);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfUsuarioId = CursorUtil.getColumnIndexOrThrow(_cursor, "usuarioId");
      final int _cursorIndexOfTitulo = CursorUtil.getColumnIndexOrThrow(_cursor, "titulo");
      final int _cursorIndexOfPrioridad = CursorUtil.getColumnIndexOrThrow(_cursor, "prioridad");
      final int _cursorIndexOfCategoria = CursorUtil.getColumnIndexOrThrow(_cursor, "categoria");
      final int _cursorIndexOfEstado = CursorUtil.getColumnIndexOrThrow(_cursor, "estado");
      final List<TareaEntity> _result = new ArrayList<TareaEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final TareaEntity _item;
        final String _tmpId;
        _tmpId = _cursor.getString(_cursorIndexOfId);
        final String _tmpUsuarioId;
        _tmpUsuarioId = _cursor.getString(_cursorIndexOfUsuarioId);
        final String _tmpTitulo;
        _tmpTitulo = _cursor.getString(_cursorIndexOfTitulo);
        final String _tmpPrioridad;
        _tmpPrioridad = _cursor.getString(_cursorIndexOfPrioridad);
        final String _tmpCategoria;
        _tmpCategoria = _cursor.getString(_cursorIndexOfCategoria);
        final String _tmpEstado;
        _tmpEstado = _cursor.getString(_cursorIndexOfEstado);
        _item = new TareaEntity(_tmpId,_tmpUsuarioId,_tmpTitulo,_tmpPrioridad,_tmpCategoria,_tmpEstado);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
