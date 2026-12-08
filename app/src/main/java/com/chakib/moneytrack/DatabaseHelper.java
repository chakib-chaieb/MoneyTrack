
package com.chakib.moneytrack;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "MoneyTrack.db";
    private static final int DATABASE_VERSION = 2;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String transactionsTable = "CREATE TABLE transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "amount REAL NOT NULL, " +
                "type TEXT NOT NULL, " +
                "category TEXT NOT NULL, " +
                "date TEXT NOT NULL)";

        db.execSQL(transactionsTable);

        String budgetsTable = "CREATE TABLE IF NOT EXISTS budgets (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "category TEXT NOT NULL UNIQUE, " +
                "amount REAL NOT NULL)";

        db.execSQL(budgetsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {

            String budgetsTable = "CREATE TABLE IF NOT EXISTS budgets (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "category TEXT NOT NULL UNIQUE, " +
                    "amount REAL NOT NULL)";

            db.execSQL(budgetsTable);
        }
    }

    // ==============================
    // TRANSACTIONS METHODS
    // ==============================

    public boolean insertTransaction(double amount, String type,
                                     String category, String date) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("amount", amount);
        values.put("type", type);
        values.put("category", category);
        values.put("date", date);

        long result = db.insert("transactions", null, values);

        return result != -1;
    }

    public Cursor getAllTransactions() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM transactions ORDER BY id ASC",
                null
        );
    }

    public boolean deleteTransaction(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "transactions",
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    public boolean updateTransaction(int id, double amount,
                                     String type, String category,
                                     String date) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("amount", amount);
        values.put("type", type);
        values.put("category", category);
        values.put("date", date);

        int result = db.update(
                "transactions",
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    // ==============================
    // BUDGET METHODS
    // ==============================

    public Cursor getAllBudgets() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM budgets ORDER BY category ASC",
                null
        );
    }

    public boolean insertOrUpdateBudget(String category, double amount) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("amount", amount);

        int updated = db.update(
                "budgets",
                values,
                "category = ?",
                new String[]{category}
        );

        if (updated > 0) {
            return true;
        }

        values.put("category", category);

        long result = db.insert("budgets", null, values);

        return result != -1;
    }

    public boolean updateBudget(int id, double amount) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("amount", amount);

        int result = db.update(
                "budgets",
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    public boolean deleteBudget(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "budgets",
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }
}
