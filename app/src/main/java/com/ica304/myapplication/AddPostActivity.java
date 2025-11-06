package com.ica304.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class AddPostActivity extends AppCompatActivity {
    private static final int PICK_IMAGE = 1;
    private EditText etUsername, etCaption;
    private ImageView imgPreview;
    private Uri selectedImageUri = null;
    private int editPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_post);

        etUsername = findViewById(R.id.etUsername);
        etCaption = findViewById(R.id.etCaption);
        imgPreview = findViewById(R.id.imgPreview);
        Button btnPilihGambar = findViewById(R.id.btnPilihGambar);
        Button btnKirim = findViewById(R.id.btnKirim);

        // Cek apakah ini mode edit
        Intent intent = getIntent();
        if (intent.hasExtra("editPosition")) {
            editPosition = intent.getIntExtra("editPosition", -1);
            etUsername.setText(intent.getStringExtra("username"));
            etCaption.setText(intent.getStringExtra("caption"));
            String uriStr = intent.getStringExtra("imageUri");
            if (uriStr != null) {
                selectedImageUri = Uri.parse(uriStr);
                imgPreview.setImageURI(selectedImageUri);
            }
            btnKirim.setText("Update");
        }

        btnPilihGambar.setOnClickListener(v -> {
            Intent pickIntent = new Intent(Intent.ACTION_PICK);
            pickIntent.setType("image/*");
            startActivityForResult(pickIntent, PICK_IMAGE);
        });

        btnKirim.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String caption = etCaption.getText().toString().trim();

            // Validasi semua input harus terisi
            if (username.isEmpty() || caption.isEmpty() || selectedImageUri == null) {
                Toast.makeText(this, "Semua data harus diisi dan gambar harus dipilih!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Kirim data balik ke MainActivity
            Intent resultIntent = new Intent();
            resultIntent.putExtra("username", username);
            resultIntent.putExtra("caption", caption);
            resultIntent.putExtra("imageUri", selectedImageUri.toString());
            resultIntent.putExtra("editPosition", editPosition);
            setResult(Activity.RESULT_OK, resultIntent);
            finish();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            imgPreview.setImageURI(selectedImageUri);
        }
    }
}
