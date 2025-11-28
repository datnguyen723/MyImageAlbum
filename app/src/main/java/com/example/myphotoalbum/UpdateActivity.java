package com.example.myphotoalbum;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;


import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class UpdateActivity extends AppCompatActivity {

    ImageView imageViewUpdate;
    EditText editTextUpdateTitle, editTextUpdateDecription;
    Button btnUpdate;
    Toolbar toolbarUpdate;

    private String title, description;
    private int id;
    private byte[] image;

    private ActivityResultLauncher<Intent> photoPickerResultLauncher;
    private Bitmap selectedImage;
    private Bitmap scaledImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update);

        imageViewUpdate = findViewById(R.id.imageViewUpdateImage);
        editTextUpdateTitle = findViewById(R.id.editTextUpdateTitle);
        editTextUpdateDecription = findViewById(R.id.editTextUpdateDecription);
        btnUpdate = findViewById(R.id.buttonUpdate);
        toolbarUpdate = findViewById(R.id.toolbarUpdate);

        id = getIntent().getIntExtra("id",-1);
        title = getIntent().getStringExtra("title");
        description = getIntent().getStringExtra("description");
        image = getIntent().getByteArrayExtra("image");

        editTextUpdateTitle.setText(title);
        editTextUpdateDecription.setText(description);
        imageViewUpdate.setImageBitmap(BitmapFactory.decodeByteArray(image,0,image.length));

        registerActivityForPhotoPicker();

        imageViewUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                photoPickerResultLauncher.launch(intent);
            }
        });

        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateData();
            }
        });

        toolbarUpdate.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

        public void updateData() {
            if (id == -1) {
                Toast.makeText(this, "There is a problem",Toast.LENGTH_LONG).show();
            }else {
                String updateTitle = editTextUpdateTitle.getText().toString();
                String updateDescription = editTextUpdateDecription.getText().toString();
                Intent intent = new Intent();
                intent.putExtra("updateTitle", updateTitle);
                intent.putExtra("updateDescription",updateDescription);
                intent.putExtra("id",id);
                if (selectedImage == null) {

                    intent.putExtra("image",image);

                } else {

                    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                    scaledImage = makeSmall(selectedImage, 300);
                    scaledImage.compress(Bitmap.CompressFormat.PNG,50,outputStream);
                    byte[] image = outputStream.toByteArray();


                    intent.putExtra("image", image);

                }

                setResult(RESULT_OK,intent);
                finish();
            }

    }

    public void registerActivityForPhotoPicker() {

        photoPickerResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {

            int resultCode = result.getResultCode();
            Intent data = result.getData();

            if (resultCode == RESULT_OK && data != null) {

                Uri selectedImageUri = data.getData();

                if (selectedImageUri != null) {
                    try {

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                            ImageDecoder.Source imageSource =  ImageDecoder.createSource(getContentResolver(),selectedImageUri);
                            selectedImage = ImageDecoder.decodeBitmap(imageSource);

                        }else {
                            selectedImage = MediaStore.Images.Media.getBitmap(getContentResolver(),selectedImageUri);
                        }

                        imageViewUpdate.setImageBitmap(selectedImage);

                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }

            }

        });

    }

    public Bitmap makeSmall(Bitmap image, int maxSize) {

        int width = image.getWidth();
        int height = image.getHeight();

        float ratio = (float) width / (float) height;
        if (ratio > 1) {
            width = maxSize;
            height = (int)(width/ratio);
        } else {
            height = maxSize;
            width = (int) (height*ratio);
        }

        return Bitmap.createScaledBitmap(image,width,height,true);
    }
}