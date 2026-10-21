package com.example.a52300036_lab07;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class ContactProvider extends ContentProvider {
    public static final String AUTHORITY = "com.example.a52300036_lab07.provider";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/contacts");
    private static final int CONTACTS = 1;
    private static final int CONTACT_ID = 2;
    private static final UriMatcher matcher = new UriMatcher(UriMatcher.NO_MATCH);
    static {
        matcher.addURI(AUTHORITY, "contacts", CONTACTS);
        matcher.addURI(AUTHORITY, "contacts/#", CONTACT_ID);
    }
    private ContactDatabaseHelper dbHelper;

    @Override
    public boolean onCreate() {
        dbHelper = new ContactDatabaseHelper(getContext());
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection, @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;
        if (matcher.match(uri) == CONTACTS) {
            cursor = db.query(ContactDatabaseHelper.TABLE, projection, selection, selectionArgs, null, null, sortOrder);
        } else {
            String id = uri.getLastPathSegment();
            cursor = db.query(ContactDatabaseHelper.TABLE, projection, ContactDatabaseHelper.COL_ID + "=?", new String[]{id}, null, null, sortOrder);
        }
        cursor.setNotificationUri(getContext().getContentResolver(), uri);
        return cursor;
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert(ContactDatabaseHelper.TABLE, null, values);
        if (id > 0) {
            Uri newUri = ContentUris.withAppendedId(CONTENT_URI, id);
            getContext().getContentResolver().notifyChange(newUri, null);
            return newUri;
        }
        return null;
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int count = matcher.match(uri) == CONTACT_ID ?
                db.delete(ContactDatabaseHelper.TABLE, ContactDatabaseHelper.COL_ID + "=?", new String[]{uri.getLastPathSegment()}) :
                db.delete(ContactDatabaseHelper.TABLE, selection, selectionArgs);
        getContext().getContentResolver().notifyChange(uri, null);
        return count;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection, @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int count = matcher.match(uri) == CONTACT_ID ?
                db.update(ContactDatabaseHelper.TABLE, values, ContactDatabaseHelper.COL_ID + "=?", new String[]{uri.getLastPathSegment()}) :
                db.update(ContactDatabaseHelper.TABLE, values, selection, selectionArgs);
        getContext().getContentResolver().notifyChange(uri, null);
        return count;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return matcher.match(uri) == CONTACTS ? "vnd.android.cursor.dir/vnd." + AUTHORITY + ".contacts" : "vnd.android.cursor.item/vnd." + AUTHORITY + ".contacts";
    }
}