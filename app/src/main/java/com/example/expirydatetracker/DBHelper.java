package com.example.expirydatetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "MedicineDB.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NAME = "MedicineTable";

    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_MFD = "mfd";
    private static final String COL_EXPIRY = "expiry";
    private static final String COL_QUANTITY = "quantity";
    private static final String COL_PACK = "pack";
    private static final String COL_MRP = "mrp";
    private static final String COL_COMPANY = "company";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT NOT NULL, " +
                COL_MFD + " TEXT NOT NULL, " +
                COL_EXPIRY + " TEXT NOT NULL, " +
                COL_QUANTITY + " INTEGER NOT NULL, " +
                COL_PACK + " TEXT, " +
                COL_MRP + " REAL NOT NULL, " +
                COL_COMPANY + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public boolean insertMedicine(String name, String mfd, String expiry, int quantity, String pack, double mrp, String company) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        cv.put(COL_MFD, mfd);
        cv.put(COL_EXPIRY, expiry);
        cv.put(COL_QUANTITY, quantity);
        cv.put(COL_PACK, pack);
        cv.put(COL_MRP, mrp);
        cv.put(COL_COMPANY, company);
        long result = db.insert(TABLE_NAME, null, cv);
        return result != -1;
    }

    public boolean updateMedicine(int id, String name, String mfd, String expiry, int quantity, String pack, double mrp, String company) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        cv.put(COL_MFD, mfd);
        cv.put(COL_EXPIRY, expiry);
        cv.put(COL_QUANTITY, quantity);
        cv.put(COL_PACK, pack);
        cv.put(COL_MRP, mrp);
        cv.put(COL_COMPANY, company);
        int result = db.update(TABLE_NAME, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    public boolean deleteMedicine(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_NAME, COL_ID + "=?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    public Cursor getAllMedicines() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME, null);
    }
}
