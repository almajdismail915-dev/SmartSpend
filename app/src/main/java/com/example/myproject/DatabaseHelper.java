
package com.example.myproject;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "smart_spend.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_TRANSACTIONS = "transactions";
    public static final String COL_ID = "transactionId";
    public static final String COL_AMOUNT = "amount";
    public static final String COL_TYPE = "type";
    public static final String COL_CATEGORY = "category";
    public static final String COL_DATE = "date";
    public static final String COL_DESC = "description";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_AMOUNT + " REAL NOT NULL, " +
                COL_TYPE + " TEXT NOT NULL, " +
                COL_CATEGORY + " TEXT NOT NULL, " +
                COL_DATE + " TEXT NOT NULL, " +
                COL_DESC + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        onCreate(db);
    }

    public boolean addTransaction(double amount, String type, String category,
                                  String date, String description) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_AMOUNT, amount);
        values.put(COL_TYPE, type);
        values.put(COL_CATEGORY, category);
        values.put(COL_DATE, date);
        values.put(COL_DESC, description);

        return db.insert(TABLE_TRANSACTIONS, null, values) != -1;
    }

    public Cursor getAllTransactions() {
        return getReadableDatabase().query(
                TABLE_TRANSACTIONS, null, null, null,
                null, null, COL_DATE + " DESC, " + COL_ID + " DESC");
    }

    public boolean updateTransaction(int transactionId, double amount, String type,
                                     String category, String date, String description) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_AMOUNT, amount);
        values.put(COL_TYPE, type);
        values.put(COL_CATEGORY, category);
        values.put(COL_DATE, date);
        values.put(COL_DESC, description);

        return db.update(TABLE_TRANSACTIONS, values, COL_ID + " = ?",
                new String[]{String.valueOf(transactionId)}) > 0;
    }

    public boolean deleteTransaction(int transactionId) {
        SQLiteDatabase db = getWritableDatabase();

        return db.delete(TABLE_TRANSACTIONS, COL_ID + " = ?",
                new String[]{String.valueOf(transactionId)}) > 0;
    }

    public int countTransactions() {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_TRANSACTIONS, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public double sumByType(String type, String month) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(" + COL_AMOUNT + "), 0) FROM " +
                        TABLE_TRANSACTIONS + " WHERE " + COL_TYPE +
                        " = ? AND " + COL_DATE + " LIKE ?",
                new String[]{type, month + "%"})) {
            return c.moveToFirst() ? c.getDouble(0) : 0;
        }
    }

    public double sumExpenseByCategory(String category, String month) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(" + COL_AMOUNT + "), 0) FROM " +
                        TABLE_TRANSACTIONS + " WHERE " + COL_TYPE +
                        " = 'EXPENSE' AND " + COL_CATEGORY + " = ? AND " +
                        COL_DATE + " LIKE ?",
                new String[]{category, month + "%"})) {
            return c.moveToFirst() ? c.getDouble(0) : 0;
        }
    }
}
