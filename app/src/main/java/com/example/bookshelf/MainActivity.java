
package com.example.bookshelf;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import androidx.appcompat.app.AlertDialog;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    DatabaseHelper databaseHelper;

    TextView txtBookCount;
    EditText edtSearch;
    Button btnAddBook;
    ListView listBooks;

    ArrayList<Book> bookList;
    BookAdapter bookAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database
        databaseHelper = new DatabaseHelper(this);

        // Connect XML components
        txtBookCount = findViewById(R.id.txtBookCount);
        edtSearch = findViewById(R.id.edtSearch);
        btnAddBook = findViewById(R.id.btnAddBook);
        listBooks = findViewById(R.id.listBooks);

        // Initialize book list and adapter
        bookList = new ArrayList<>();
        bookAdapter = new BookAdapter(this, bookList);
        listBooks.setAdapter(bookAdapter);

        loadBooks("");

        listBooks.setOnItemClickListener((parent, view, position, id) -> {

            Book selectedBook = bookList.get(position);

            String[] options = {"Edit Book", "Delete Book"};

            new AlertDialog.Builder(MainActivity.this)
                    .setTitle(selectedBook.getTitle())
                    .setItems(options, (dialog, which) -> {

                        if (which == 0) {

                            Intent intent = new Intent(
                                    MainActivity.this,
                                    AddBookActivity.class
                            );

                            intent.putExtra("book_id", selectedBook.getId());
                            intent.putExtra("book_title", selectedBook.getTitle());
                            intent.putExtra("book_author", selectedBook.getAuthor());
                            intent.putExtra("book_year", selectedBook.getYearPublished());
                            intent.putExtra("book_available", selectedBook.isAvailable());

                            startActivity(intent);
                        }else if (which == 1) {

                            new AlertDialog.Builder(MainActivity.this)
                                    .setTitle("Delete Book")
                                    .setMessage("Are you sure you want to delete this book?")
                                    .setPositiveButton("Yes", (deleteDialog, deleteWhich) -> {

                                        boolean deleted = databaseHelper.deleteBook(
                                                selectedBook.getId()
                                        );

                                        if (deleted) {
                                            Toast.makeText(
                                                    MainActivity.this,
                                                    "Book deleted successfully",
                                                    Toast.LENGTH_SHORT
                                            ).show();

                                            loadBooks(edtSearch.getText().toString());

                                        } else {
                                            Toast.makeText(
                                                    MainActivity.this,
                                                    "Failed to delete book",
                                                    Toast.LENGTH_SHORT
                                            ).show();
                                        }

                                    })
                                    .setNegativeButton("No", null)
                                    .show();
                        }

                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // Open Add Book screen
        btnAddBook.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AddBookActivity.class
            );
            startActivity(intent);
        });

        // Search books
        edtSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                loadBooks(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    // Load books from database
    private void loadBooks(String keyword) {

        bookList.clear();

        Cursor cursor;

        if (keyword == null || keyword.trim().isEmpty()) {
            cursor = databaseHelper.getAllBooks();
        } else {
            cursor = databaseHelper.searchBooks(keyword.trim());
        }

        if (cursor != null) {

            try {
                while (cursor.moveToNext()) {

                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_ID));

                    String title = cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_TITLE));

                    String author = cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_AUTHOR));

                    int year = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_YEAR));

                    boolean available = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_AVAILABLE)) == 1;

                    Book book = new Book(
                            id, title, author, year, available
                    );

                    bookList.add(book);
                }
            } finally {
                cursor.close();
            }
        }

        // Update displayed list
        bookAdapter.notifyDataSetChanged();

        // Show total number of books
        txtBookCount.setText(
                String.valueOf(databaseHelper.getBookCount())
        );
    }

    // Refresh list whenever the screen becomes visible
    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && bookAdapter != null) {
            loadBooks(edtSearch.getText().toString());
        }
    }
}
