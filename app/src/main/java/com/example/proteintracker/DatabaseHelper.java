package com.example.proteintracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME    = "protein_tracker.db";
    private static final int    DB_VERSION = 1;

    private static final String TABLE_LOGS = "meal_logs";
    private static final String COL_ID       = "id";
    private static final String COL_FOOD     = "food_name";
    private static final String COL_PROTEIN  = "protein";
    private static final String COL_TIME     = "time";
    private static final String COL_DATE     = "date";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_LOGS + " (" +
            COL_ID      + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_FOOD    + " TEXT NOT NULL, " +
            COL_PROTEIN + " REAL NOT NULL, " +
            COL_TIME    + " TEXT NOT NULL, " +
            COL_DATE    + " TEXT NOT NULL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOGS);
        onCreate(db);
    }

    // Insert a meal log entry
    public long insertLog(MealLog log) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FOOD,    log.getFoodName());
        values.put(COL_PROTEIN, log.getProtein());
        values.put(COL_TIME,    log.getTime());
        values.put(COL_DATE,    log.getDate());
        long result = db.insert(TABLE_LOGS, null, values);
        db.close();
        return result;
    }

    // Get all logs for a specific date
    public List<MealLog> getLogsByDate(String date) {
        List<MealLog> logs = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_LOGS, null,
            COL_DATE + "=?", new String[]{date},
            null, null, COL_ID + " DESC");

        if (cursor.moveToFirst()) {
            do {
                MealLog log = new MealLog(
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_FOOD)),
                    cursor.getFloat(cursor.getColumnIndexOrThrow(COL_PROTEIN)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TIME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE))
                );
                log.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                logs.add(log);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return logs;
    }

    // Get all distinct dates that have logs (for history)
    public List<String> getDistinctDates() {
        List<String> dates = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT DISTINCT " + COL_DATE + " FROM " + TABLE_LOGS + " ORDER BY " + COL_DATE + " DESC",
            null);
        if (cursor.moveToFirst()) {
            do { dates.add(cursor.getString(0)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return dates;
    }

    // Get total protein consumed for a date
    public float getTotalProteinByDate(String date) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT SUM(" + COL_PROTEIN + ") FROM " + TABLE_LOGS + " WHERE " + COL_DATE + "=?",
            new String[]{date});
        float total = 0;
        if (cursor.moveToFirst()) total = cursor.getFloat(0);
        cursor.close();
        db.close();
        return total;
    }

    // Delete a log entry by id
    public void deleteLog(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_LOGS, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }
}
