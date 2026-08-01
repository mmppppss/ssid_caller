package com.mmppppss.bytes;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "ussd.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "numbers";
    private static final String COL_ID = "id";
    private static final String COL_LABEL = "label";
    private static final String COL_CODE = "code";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE + "(" +
			COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
			COL_LABEL + " TEXT NOT NULL, " +
			COL_CODE + " TEXT NOT NULL)";
        db.execSQL(sql);

        // SEEDER: Insertar datos por defecto solo la primera vez
        seedData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

	// NUEVO: Método para cargar datos iniciales de ENTEL
    private void seedData(SQLiteDatabase db) {
		
		insertSeed(db, "SALDO", "*105#");
        insertSeed(db, "DIA ENTEL DOBLE CARGA", "*10*4#");

        insertSeed(db, "200MB 2Bs", "*10*1*2*1#");
        insertSeed(db, "350MB + WHA 3Bs", "*10*1*2*2#");

        insertSeed(db, "WHA 5 Dias 10Bs", "*10*3*1*1#");
        insertSeed(db, "WHA 10 Dias 15Bs", "*10*3*1*2#");
    }

    private void insertSeed(SQLiteDatabase db, String label, String code) {
        ContentValues cv = new ContentValues();
        cv.put(COL_LABEL, label);
        cv.put(COL_CODE, code);
        db.insert(TABLE, null, cv);
    }

    // INSERT normal
    public long addNumber(String label, String code) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_LABEL, label);
        cv.put(COL_CODE, code);
        long id = db.insert(TABLE, null, cv);
        db.close();
        return id;
    }

    // SELECT ALL
    public ArrayList<NumberModel> getAllNumbers() {
        ArrayList<NumberModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE + " ORDER BY id ASC", null);
        if (c.moveToFirst()) {
            do {
                list.add(new NumberModel(
							 c.getInt(0), c.getString(1), c.getString(2)
						 ));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return list;
    }

    // DELETE
    public void deleteNumber(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }
}
