
package com.example.bookshelf;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.Calendar;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database details
    private static final String DATABASE_NAME = "library.db";
    private static final int DATABASE_VERSION = 1;

    // Table details
    public static final String TABLE_BOOKS = "books";

    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_AUTHOR = "author";
    public static final String COL_YEAR = "year_published";
    public static final String COL_AVAILABLE = "available";

    // Constructor
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create database table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String CREATE_TABLE = "CREATE TABLE " + TABLE_BOOKS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_AUTHOR + " TEXT NOT NULL, "
                + COL_YEAR + " INTEGER NOT NULL, "
                + COL_AVAILABLE + " INTEGER NOT NULL)";

        db.execSQL(CREATE_TABLE);
    }

    // Upgrade database
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion,
                          int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        onCreate(db);
    }

    // Validate book details
    public boolean isValidBook(String title, String author, int year) {

        int currentYear = Calendar.getInstance()
                .get(Calendar.YEAR);

        return title != null && !title.trim().isEmpty()
                && author != null && !author.trim().isEmpty()
                && year >= 1000 && year <= currentYear;
    }

    // Add a new book
    public boolean addBook(String title, String author,
                           int year, boolean available) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_TITLE, title.trim());
        values.put(COL_AUTHOR, author.trim());
        values.put(COL_YEAR, year);
        values.put(COL_AVAILABLE, available ? 1 : 0);

        long result = db.insert(TABLE_BOOKS, null, values);

        return result != -1;
    }

    // Display all books
    public Cursor getAllBooks() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_BOOKS,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC"
        );
    }

    // Update a book
    public boolean updateBook(int id, String title,
                              String author, int year,
                              boolean available) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_TITLE, title.trim());
        values.put(COL_AUTHOR, author.trim());
        values.put(COL_YEAR, year);
        values.put(COL_AVAILABLE, available ? 1 : 0);

        int result = db.update(
                TABLE_BOOKS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    // Delete a book
    public boolean deleteBook(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_BOOKS,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    // Search books by title
    public Cursor searchBooks(String keyword) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_BOOKS,
                null,
                COL_TITLE + " LIKE ?",
                new String[]{"%" + keyword + "%"},
                null,
                null,
                COL_TITLE + " ASC"
        );
    }

    // Get total number of books
    public int getBookCount() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_BOOKS,
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }
}
