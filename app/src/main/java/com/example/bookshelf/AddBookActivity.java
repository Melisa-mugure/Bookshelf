
package com.example.bookshelf;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddBookActivity extends AppCompatActivity {

    EditText edtTitle, edtAuthor, edtYear;
    Spinner spnAvailability;
    Button btnSaveBook, btnCancel;

    DatabaseHelper databaseHelper;

    int bookId = -1;
    boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_book);

        // Initialize database
        databaseHelper = new DatabaseHelper(this);

        // Check whether we are editing an existing book
        if (getIntent().hasExtra("book_id")) {
            isEditMode = true;
            bookId = getIntent().getIntExtra("book_id", -1);
        }

        // Connect XML elements
        edtTitle = findViewById(R.id.edtTitle);
        edtAuthor = findViewById(R.id.edtAuthor);
        edtYear = findViewById(R.id.edtYear);
        spnAvailability = findViewById(R.id.spnAvailability);

        btnSaveBook = findViewById(R.id.btnSaveBook);
        btnCancel = findViewById(R.id.btnCancel);

        // Set availability options
        String[] availabilityOptions = {
                "Available",
                "Not Available"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                availabilityOptions
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spnAvailability.setAdapter(adapter);

        // Load existing book details when editing
        if (isEditMode) {

            edtTitle.setText(
                    getIntent().getStringExtra("book_title")
            );

            edtAuthor.setText(
                    getIntent().getStringExtra("book_author")
            );

            edtYear.setText(String.valueOf(
                    getIntent().getIntExtra("book_year", 0)
            ));

            boolean available = getIntent().getBooleanExtra(
                    "book_available", true
            );

            spnAvailability.setSelection(available ? 0 : 1);

            btnSaveBook.setText("Update Book");
        }

        // Save or update book
        btnSaveBook.setOnClickListener(v -> saveBook());

        // Cancel button
        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveBook() {

        String title = edtTitle.getText().toString().trim();
        String author = edtAuthor.getText().toString().trim();
        String yearText = edtYear.getText().toString().trim();

        // Check empty fields
        if (title.isEmpty()) {
            edtTitle.setError("Book title is required");
            edtTitle.requestFocus();
            return;
        }

        if (author.isEmpty()) {
            edtAuthor.setError("Author is required");
            edtAuthor.requestFocus();
            return;
        }

        if (yearText.isEmpty()) {
            edtYear.setError("Publication year is required");
            edtYear.requestFocus();
            return;
        }

        // Convert publication year to integer
        int year;

        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException e) {
            edtYear.setError("Enter a valid year");
            edtYear.requestFocus();
            return;
        }

        // Validate book details
        if (!databaseHelper.isValidBook(title, author, year)) {
            edtYear.setError(
                    "Year must be between 1000 and the current year"
            );
            edtYear.requestFocus();
            return;
        }

        // Get availability
        boolean available =
                spnAvailability.getSelectedItemPosition() == 0;

        // Add a new book or update an existing book
        boolean success;

        if (isEditMode) {

            success = databaseHelper.updateBook(
                    bookId,
                    title,
                    author,
                    year,
                    available
            );

        } else {

            success = databaseHelper.addBook(
                    title,
                    author,
                    year,
                    available
            );
        }

        // Display result
        if (success) {

            Toast.makeText(
                    this,
                    isEditMode
                            ? "Book updated successfully!"
                            : "Book added successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Operation failed. Please try again.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
