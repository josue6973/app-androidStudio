package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public final class MovimientoDbHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "saldo_real.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_MOVIMIENTOS = "movimientos";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_CONCEPTO = "concepto";
    private static final String COLUMN_MONTO_CENTAVOS = "monto_centavos";
    private static final String COLUMN_TIPO = "tipo";
    private static final String COLUMN_FECHA_MILLIS = "fecha_millis";

    public MovimientoDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + TABLE_MOVIMIENTOS + " (" +
                        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COLUMN_CONCEPTO + " TEXT NOT NULL, " +
                        COLUMN_MONTO_CENTAVOS + " INTEGER NOT NULL CHECK (" +
                        COLUMN_MONTO_CENTAVOS + " > 0), " +
                        COLUMN_TIPO + " TEXT NOT NULL, " +
                        COLUMN_FECHA_MILLIS + " INTEGER NOT NULL" +
                        ")"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // La versión 1 es la primera versión pública de la base de datos.
    }

    public long insertar(Movimiento movimiento) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_CONCEPTO, movimiento.getConcepto());
        values.put(COLUMN_MONTO_CENTAVOS, movimiento.getMontoCentavos());
        values.put(COLUMN_TIPO, movimiento.getTipo().name());
        values.put(COLUMN_FECHA_MILLIS, movimiento.getFechaMillis());
        return getWritableDatabase().insert(TABLE_MOVIMIENTOS, null, values);
    }

    public List<Movimiento> obtenerTodos() {
        List<Movimiento> movimientos = new ArrayList<>();
        String[] columns = {
                COLUMN_ID,
                COLUMN_CONCEPTO,
                COLUMN_MONTO_CENTAVOS,
                COLUMN_TIPO,
                COLUMN_FECHA_MILLIS
        };

        try (Cursor cursor = getReadableDatabase().query(
                TABLE_MOVIMIENTOS,
                columns,
                null,
                null,
                null,
                null,
                COLUMN_FECHA_MILLIS + " DESC, " + COLUMN_ID + " DESC"
        )) {
            int idIndex = cursor.getColumnIndexOrThrow(COLUMN_ID);
            int conceptoIndex = cursor.getColumnIndexOrThrow(COLUMN_CONCEPTO);
            int montoIndex = cursor.getColumnIndexOrThrow(COLUMN_MONTO_CENTAVOS);
            int tipoIndex = cursor.getColumnIndexOrThrow(COLUMN_TIPO);
            int fechaIndex = cursor.getColumnIndexOrThrow(COLUMN_FECHA_MILLIS);

            while (cursor.moveToNext()) {
                movimientos.add(new Movimiento(
                        cursor.getLong(idIndex),
                        cursor.getString(conceptoIndex),
                        cursor.getLong(montoIndex),
                        TipoMovimiento.valueOf(cursor.getString(tipoIndex)),
                        cursor.getLong(fechaIndex)
                ));
            }
        }
        return movimientos;
    }

    public boolean eliminar(long id) {
        return getWritableDatabase().delete(
                TABLE_MOVIMIENTOS,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }
}
