package com.example.filmes;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EditMovieActivity extends AppCompatActivity {

    public static final String MOVIE_ID = "MOVIE_ID";
    private SQLiteDatabase database;
    private final int IMAGE_CODE = 7;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_movie);
        ActionBar actionBar = getSupportActionBar();
        if(actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
        int _id = (Integer) getIntent().getExtras().get(MOVIE_ID);
        EditText idEdit = findViewById(R.id.movie_id);
        ImageView pictureEdit = findViewById(R.id.picture);
        EditText titleEdit = findViewById(R.id.movie_title);
        EditText descriptionEdit = findViewById(R.id.movie_description);
        Cursor cursor = null;
        try {
            SQLiteOpenHelper databaseHelper = new DatabaseHelper(this);
            database = databaseHelper.getReadableDatabase();
            cursor = database.query("movies",
                    new String[]{"_id", "picture", "title", "description"},
                    "_id = ?",
                    new String[]{String.valueOf(_id)},
                    null, null, null, null);
            if(cursor.moveToFirst()) {
                int pictureIndex = cursor.getColumnIndex("picture");
                int titleIndex = cursor.getColumnIndex("title");
                int descriptionIndex = cursor.getColumnIndex("description");
                byte[] picture = pictureIndex != -1 ? cursor.getBlob(pictureIndex) : null;
                String title = titleIndex != -1 ? cursor.getString(titleIndex) : "";
                String description = descriptionIndex != -1 ? cursor.getString(descriptionIndex) : "";
                if(picture != null && picture.length > 0) {
                    ByteArrayInputStream inputStream = new ByteArrayInputStream(picture);
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                    if(bitmap != null) {
                        pictureEdit.setImageBitmap(bitmap);
                    }
                }
                idEdit.setText(String.valueOf(_id));
                titleEdit.setText(title);
                descriptionEdit.setText(description);
                idEdit.setKeyListener(null);
            }
            else {
                showToast("Filme inexistente");
            }
        }
        catch(SQLiteException e) {
            showToast("Erro ao carregar informações do filme");
        }
        finally {
            if(cursor != null) {
                cursor.close();
            }
            if(database != null && database.isOpen()) {
                database.close();
            }
        }
    }

    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if(item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void editMovie(View view) {
        EditText idEdit = findViewById(R.id.movie_id);
        ImageView pictureView = findViewById(R.id.picture);
        Drawable currentDrawable = pictureView.getDrawable();
        Drawable defaultDrawable = ContextCompat.getDrawable(this, android.R.drawable.ic_menu_camera);
        if(currentDrawable == null || defaultDrawable == null ||
                currentDrawable.getConstantState() == null || defaultDrawable.getConstantState() == null ||
                currentDrawable.getConstantState().equals(defaultDrawable.getConstantState())) {
            showToast("Selecione uma imagem para o filme");
            return;
        }
        if(!(currentDrawable instanceof BitmapDrawable)) {
            showToast("Erro ao carregar imagem do filme");
            return;
        }
        Bitmap original = ((BitmapDrawable) currentDrawable).getBitmap();
        Bitmap resized = Bitmap.createScaledBitmap(original, 600, 800, true);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        resized.compress(Bitmap.CompressFormat.JPEG, 85, bos);
        byte[] bArray = bos.toByteArray();
        EditText titleEdit = findViewById(R.id.movie_title);
        EditText descriptionEdit = findViewById(R.id.movie_description);
        String _id = idEdit.getText().toString();
        String title = titleEdit.getText().toString().toUpperCase().trim();
        String description = descriptionEdit.getText().toString().toUpperCase().trim();
        if(title.equals("")) {
            titleEdit.setError("Informe o título do filme");
            return;
        }
        Cursor cursor = null;
        try {
            SQLiteOpenHelper databaseHelper = new DatabaseHelper(this);
            database = databaseHelper.getWritableDatabase();
            cursor = database.query("movies",
                    new String[]{"_id"},
                    "title = ? AND _id != ?",
                    new String[]{title, _id},
                    null, null, null);
            if(cursor.moveToFirst()) {
                showToast("Esse título de filme já foi registrado");
                return;
            }
            ContentValues movieValues = new ContentValues();
            String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            movieValues.put("picture", bArray);
            movieValues.put("title", title);
            movieValues.put("description", description);
            movieValues.put("timestamp", now);
            database.update("movies",
                    movieValues,
                    "_id = ?",
                    new String[]{_id});
            showToast("Filme editado com sucesso");
            Intent intent = new Intent(EditMovieActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
        catch(SQLiteException e) {
            showToast("Erro ao editar filme");
        }
        finally {
            if(cursor != null) {
                cursor.close();
            }
            if(database != null && database.isOpen()) {
                database.close();
            }
        }
    }

    public void addPicture(View view) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Selecione a imagem do filme"), IMAGE_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == IMAGE_CODE && resultCode == Activity.RESULT_OK) {
            if(data != null) {
                try {
                    InputStream inputStream = getContentResolver().openInputStream(data.getData());
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                    if(bitmap != null) {
                        ImageView pictureView = findViewById(R.id.picture);
                        pictureView.setImageBitmap(bitmap);
                    }
                    else {
                        showToast("Erro ao carregar imagem");
                    }
                }
                catch(FileNotFoundException e) {
                    showToast("Erro ao atualizar imagem do filme");
                }
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if(database != null && database.isOpen()) {
            database.close();
        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

}