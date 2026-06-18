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
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

public class AddMovieActivity extends AppCompatActivity {

    private SQLiteDatabase database;
    private final int IMAGE_CODE = 7;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_movie);
        ActionBar actionBar = getSupportActionBar();
        if(actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
    }

    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if(item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void saveMovie(View view) {
        ImageView pictureView = findViewById(R.id.picture);
        Drawable currentDrawable = pictureView.getDrawable();
        Drawable defaultDrawable = ContextCompat.getDrawable(this, android.R.drawable.ic_menu_camera);
        if(currentDrawable.getConstantState().equals(defaultDrawable.getConstantState())) {
            showToast("Selecione uma imagem para o filme");
            return;
        }
        Bitmap original = ((BitmapDrawable) pictureView.getDrawable()).getBitmap();
        Bitmap resized = Bitmap.createScaledBitmap(original, 600, 800, true);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        resized.compress(Bitmap.CompressFormat.JPEG, 85, bos);
        byte[] bArray = bos.toByteArray();
        EditText titleEdit = findViewById(R.id.movie_title);
        EditText descriptionEdit = findViewById(R.id.movie_description);
        String title = titleEdit.getText().toString().toUpperCase().trim();
        String description = descriptionEdit.getText().toString().toUpperCase().trim();
        if(title.isEmpty()) {
            titleEdit.setError("Informe o título do filme");
            return;
        }
        Cursor cursor = null;
        try {
            SQLiteOpenHelper databaseHelper = new DatabaseHelper(this);
            database = databaseHelper.getWritableDatabase();
            cursor = database.query("movies",
                    new String[]{"_id"},
                    "title = ?",
                    new String[]{title},
                    null, null, null);
            if(cursor.moveToFirst()) {
                showToast("Esse título de filme já foi registrado");
                return;
            }
            ContentValues movieValues = new ContentValues();
            movieValues.put("picture", bArray);
            movieValues.put("title", title);
            movieValues.put("description", description);
            long result = database.insert("movies", null, movieValues);
            if(result == -1) {
                showToast("Erro ao salvar filme");
                return;
            }
            pictureView.setImageResource(android.R.drawable.ic_menu_camera);
            titleEdit.setText("");
            descriptionEdit.setText("");
            showToast("Filme salvo com sucesso");
            Intent intent = new Intent(AddMovieActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
        catch(SQLiteException e) {
            showToast("Erro ao tentar salvar filme");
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
                    ImageView pictureView = findViewById(R.id.picture);
                    pictureView.setImageBitmap(bitmap);
                }
                catch(FileNotFoundException e) {
                    showToast("Erro ao tentar adicionar imagem do filme");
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