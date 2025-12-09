package com.example.supermarket;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class SupermarketDbHelper extends SQLiteOpenHelper {
    public static final int DATABASE_VERSION = 1;
    public static final String DATABASE_NAME = "Supermarket.db";

    private static final String SQL_CREATE_ENTRIES = 
        "CREATE TABLE " + ProductContract.ProductEntry.TABLE_NAME + " (" +
        ProductContract.ProductEntry._ID + " INTEGER PRIMARY KEY," +
        ProductContract.ProductEntry.COLUMN_NAME_NOMBRE + " TEXT," +
        ProductContract.ProductEntry.COLUMN_NAME_PRECIO + " REAL," +
        ProductContract.ProductEntry.COLUMN_NAME_COORD_X + " INTEGER," +
        ProductContract.ProductEntry.COLUMN_NAME_COORD_Y + " INTEGER," +
        ProductContract.ProductEntry.COLUMN_NAME_CANTIDAD + " INTEGER DEFAULT 0)";

    private static final String SQL_DELETE_ENTRIES = 
        "DROP TABLE IF EXISTS " + ProductContract.ProductEntry.TABLE_NAME;

    public SupermarketDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_ENTRIES);
    }

    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL(SQL_DELETE_ENTRIES);
        onCreate(db);
    }

    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onUpgrade(db, oldVersion, newVersion);
    }
}
