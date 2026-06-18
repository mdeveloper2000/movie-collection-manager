package com.example.filmes;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import java.io.ByteArrayInputStream;

public class ShowMovieActivity extends AppCompatActivity {

    public static final String MOVIE_TITLE = "MOVIE_TITLE";
    public static int MOVIE_ID = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_movie);
        ActionBar actionBar = getSupportActionBar();
        if(actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
        TextView idText = findViewById(R.id._id);
        ImageView pictureView = findViewById(R.id.picture);
        TextView titleText = findViewById(R.id.title);
        TextView descriptionText = findViewById(R.id.description);
        Cursor cursor =  null;
        try {
            String movieTitle = getIntent().getStringExtra(MOVIE_TITLE);
            SQLiteOpenHelper databaseHelper = new DatabaseHelper(this);
            SQLiteDatabase database = databaseHelper.getReadableDatabase();
            cursor = database.query("movies",
                    new String[]{"_id", "picture", "title", "description"},
                    "title = ?",
                    new String[]{movieTitle},
                    null, null, null, null);
            if(cursor.getCount() > 0) {
                cursor.moveToFirst();
                int _id  = cursor.getInt(0);
                MOVIE_ID = _id;
                byte[] picture = cursor.getBlob(1);
                String title = cursor.getString(2);
                String description = cursor.getString(3);
                if(picture != null && picture.length > 0) {
                    ByteArrayInputStream inputStream = new ByteArrayInputStream(picture);
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                    if(bitmap != null) {
                        pictureView.setImageBitmap(bitmap);
                    }
                    else {
                        showToast("Erro ao carregar imagem do filme");
                    }
                }
                idText.setText(String.valueOf(_id));
                titleText.setText(title);
                descriptionText.setText(description);
            }
            else {
                showToast("Filme não encontrado");
            }
        }
        catch(SQLiteException e) {
            showToast("Erro ao carregar informações do filme");
        }
        finally {
            if(cursor != null) {
                cursor.close();
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if(item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void editMovie(View view) {
        Intent intent = new Intent(ShowMovieActivity.this, EditMovieActivity.class);
        intent.putExtra(EditMovieActivity.MOVIE_ID, MOVIE_ID);
        startActivity(intent);
    }

    public void deleteMovie(View view) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirmação");
        builder.setMessage("Tem certeza que deseja deletar este filme?");
        builder.setPositiveButton("Sim", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                SQLiteOpenHelper databaseHelper = new DatabaseHelper(ShowMovieActivity.this);
                SQLiteDatabase db = databaseHelper.getWritableDatabase();
                int rowsDeleted = db.delete("movies", "_id = ?", new String[]{String.valueOf(MOVIE_ID)});
                if(rowsDeleted > 0) {
                    Toast.makeText(ShowMovieActivity.this, "Filme deletado com sucesso", Toast.LENGTH_SHORT).show();
                    finish();
                }
                else {
                    Toast.makeText(ShowMovieActivity.this, "Erro ao deletar o filme", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

}