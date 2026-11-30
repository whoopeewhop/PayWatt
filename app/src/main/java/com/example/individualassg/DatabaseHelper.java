package com.example.individualassg;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "paywatt.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_BILLS = "bills";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT, " +
                "billing_year INTEGER NOT NULL, " +
                "units INTEGER, " +
                "total_charges REAL, " +
                "rebate_percent INTEGER, " +
                "rebate_amount REAL, " +
                "final_cost REAL)";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion,
                          int newVersion) {

        if (oldVersion < 2) {
            db.execSQL(
                    "ALTER TABLE " + TABLE_BILLS +
                            " ADD COLUMN billing_year INTEGER NOT NULL DEFAULT 2026"
            );
        }
    }

    public boolean insertBill(String month, int billingYear, int units,
                              double totalCharges, int rebatePercent,
                              double rebateAmount, double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("billing_year", billingYear);
        values.put("units", units);
        values.put("total_charges", totalCharges);
        values.put("rebate_percent", rebatePercent);
        values.put("rebate_amount", rebateAmount);
        values.put("final_cost", finalCost);

        long result = db.insert(TABLE_BILLS, null, values);

        db.close();

        return result != -1;
    }

    public android.database.Cursor getAllBills() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT id, month, final_cost FROM bills ORDER BY id DESC",
                null
        );
    }

    public Cursor getBillsByYear(int year) {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT id, month, final_cost FROM bills " +
                        "WHERE billing_year = ? ORDER BY id DESC",
                new String[]{String.valueOf(year)}
        );
    }

    public Cursor getBillById(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM bills WHERE id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    public boolean deleteBill(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_BILLS,
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    public boolean updateBill(int id, String month, int billingYear,
                              int units, double totalCharges,
                              int rebatePercent, double rebateAmount,
                              double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("billing_year", billingYear);
        values.put("units", units);
        values.put("total_charges", totalCharges);
        values.put("rebate_percent", rebatePercent);
        values.put("rebate_amount", rebateAmount);
        values.put("final_cost", finalCost);

        int result = db.update(
                TABLE_BILLS,
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return result > 0;
    }

}
