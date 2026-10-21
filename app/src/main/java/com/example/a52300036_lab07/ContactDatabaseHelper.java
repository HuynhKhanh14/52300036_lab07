package com.example.a52300036_lab07;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class ContactDatabaseHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "contacts_52300036.db";
    public static final int DB_VERSION = 1;
    public static final String TABLE = "contacts";
    public static final String COL_ID = "_id";
    public static final String COL_FIRST = "first_name";
    public static final String COL_LAST = "last_name";
    public static final String COL_PHONE = "phone";

    public ContactDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FIRST + " TEXT, " + COL_LAST + " TEXT, " + COL_PHONE + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }
}