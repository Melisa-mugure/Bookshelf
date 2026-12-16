
package com.example.bookshelf;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class BookAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<Book> bookList;

    public BookAdapter(Context context, ArrayList<Book> bookList) {
        this.context = context;
        this.bookList = bookList;
    }

    @Override
    public int getCount() {
        return bookList.size();
    }

    @Override
    public Object getItem(int position) {
        return bookList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return bookList.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView,
                        ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_book, parent, false);
        }

        TextView txtTitle = convertView.findViewById(R.id.txtTitle);
        TextView txtAuthor = convertView.findViewById(R.id.txtAuthor);
        TextView txtYear = convertView.findViewById(R.id.txtYear);
        TextView txtAvailability =
                convertView.findViewById(R.id.txtAvailability);

        Book book = bookList.get(position);

        txtTitle.setText(book.getTitle());
        txtAuthor.setText(book.getAuthor());
        txtYear.setText("Year: " + book.getYearPublished());

        if (book.isAvailable()) {
            txtAvailability.setText("Available");
            txtAvailability.setTextColor(Color.rgb(36, 131, 74));
        } else {
            txtAvailability.setText("Not Available");
            txtAvailability.setTextColor(Color.RED);
        }

        return convertView;
    }
}
