package com.example.filmes;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private SQLiteDatabase database;
    private Cursor cursor;
    private SimpleCursorAdapter listAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ListView latestMovies = findViewById(R.id.latest_movies);
        listAdapter = new SimpleCursorAdapter(this,
                android.R.layout.simple_list_item_1,
                null,
                new String[]{"title"},
                new int[]{android.R.id.text1},
                0);
        latestMovies.setAdapter(listAdapter);
        latestMovies.setOnItemClickListener((parent, view, position, id) -> {
            Cursor c = (Cursor) listAdapter.getItem(position);
            int titleIndex = c.getColumnIndex("title");
            if(titleIndex != -1) {
                String movie = c.getString(titleIndex);
                Intent intent = new Intent(MainActivity.this, ShowMovieActivity.class);
                intent.putExtra(ShowMovieActivity.MOVIE_TITLE, movie);
                startActivity(intent);
            }
        });
        loadLatestMovies();
    }

    private void loadLatestMovies() {
        closeResources();
        try {
            SQLiteOpenHelper databaseHelper = new DatabaseHelper(this);
            database = databaseHelper.getReadableDatabase();
            cursor = database.query("movies",
                    new String[]{"_id", "title"},
                    null, null, null, null, "timestamp DESC", "10");
            if(cursor.moveToFirst()) {
                listAdapter.changeCursor(cursor);
            }
            else {
                listAdapter.changeCursor(new android.database.MatrixCursor(new String[]{"_id", "title"}));
                showToast("Nenhum filme registrado");
            }
        }
        catch(SQLiteException e) {
            showToast("Erro ao carregar filmes");
        }
    }

    public void searchMovie(View view) {
        EditText searchInput = findViewById(R.id.search_input);
        String queryText = searchInput.getText().toString().trim();
        if(queryText.isEmpty()) {
            showToast("Informe o título do filme para pesquisar");
            return;
        }
        Cursor searchCursor = null;
        try {
            searchCursor = database.query("movies",
                    new String[]{"_id", "title"},
                    "title LIKE ?",
                    new String[]{"%" + queryText + "%"},
                    null, null, "timestamp DESC");
            if(searchCursor.moveToFirst()) {
                closeResources();
                listAdapter.changeCursor(searchCursor);
                cursor = searchCursor;
                searchCursor = null;
            }
            else {
                listAdapter.changeCursor(new android.database.MatrixCursor(new String[]{"_id", "title"}));
                showToast("Nenhum filme encontrado com esse título");
            }
        }
        catch(SQLiteException e) {
            showToast("Erro ao pesquisar no banco de dados");
        }
        finally {
            if(searchCursor != null && searchCursor != cursor && !searchCursor.isClosed()) {
                searchCursor.close();
            }
        }

    }

    public void addMovie(View view) {
        Intent intent = new Intent(MainActivity.this, AddMovieActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        EditText searchInput = findViewById(R.id.search_input);
        searchInput.setText("");
        searchInput.clearFocus();
        loadLatestMovies();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        closeResources();
    }

    private void closeResources() {
        if(cursor != null && !cursor.isClosed()) {
            cursor.close();
        }
        if(database != null && database.isOpen()) {
            database.close();
        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

}