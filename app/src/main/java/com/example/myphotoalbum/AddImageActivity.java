package com.example.myphotoalbum;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;


import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;

public class AddImageActivity extends AppCompatActivity {

    private ImageView ivAddImage;
    private EditText editTextAddtitle, editTextAddDecription;
    private Button btnAdd;
    private MaterialToolbar toolbar;
    private ActivityResultLauncher<String[]> permissionResultLauncher;
    private int deniedPermissionCount = 0;
    private ArrayList<String> permisssionList = new ArrayList<>();
    private ConstraintLayout constraintLayout;
    private ActivityResultLauncher<Intent> photoPickerResultLauncher;
    private Bitmap selectedImage;
    private Bitmap scaledImage;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_image);

        ivAddImage = findViewById(R.id.imageViewAddImage);
        editTextAddtitle = findViewById(R.id.editTextAddTitle);
        editTextAddDecription = findViewById(R.id.editTextAddDecription);
        btnAdd = findViewById(R.id.buttonAdd);
        toolbar = findViewById(R.id.toolbar);
        constraintLayout = findViewById(R.id.mainAddImage);

        if (Build.VERSION.SDK_INT > 33) {
            permisssionList.add(Manifest.permission.READ_MEDIA_IMAGES);
            permisssionList.add(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED);
        } else if (Build.VERSION.SDK_INT >32) {
            permisssionList.add(Manifest.permission.READ_MEDIA_IMAGES);
        } else {
            permisssionList.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }

        registerActivityForMultiPermission();

        registerActivityForPhotoPicker();

        ivAddImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (haspermission()) {
                    openPhotoPicker();
                }else {
                    shouldShowPermissionRationableIfNeeded();
                }
            }
        });

        btnAdd.setOnClickListener(v -> {

            if (selectedImage == null) {
                Toast.makeText(this, "Please select an image",Toast.LENGTH_LONG).show();
            } else {
                String title = editTextAddtitle.getText().toString();
                String decription = editTextAddDecription.getText().toString();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                scaledImage = makeSmall(selectedImage, 300);
                scaledImage.compress(Bitmap.CompressFormat.PNG,50,outputStream);
                byte[] image = outputStream.toByteArray();

                Intent intent = new Intent();
                intent.putExtra("title", title);
                intent.putExtra("decription",decription);
                intent.putExtra("image", image);
                setResult(RESULT_OK,intent);
                finish();
            }

        });

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    public void registerActivityForMultiPermission() {

        permissionResultLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result ->{

            boolean allGranted = true;
            for (boolean isAllowed : result.values()) {
                if (!isAllowed) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                openPhotoPicker();
            }else {
                deniedPermissionCount++;
                if (deniedPermissionCount < 2) {
                    shouldShowPermissionRationableIfNeeded();
                } else {
                    AlertDialog.Builder builder = new AlertDialog.Builder(AddImageActivity.this);
                    builder.setTitle("Photo Album");
                    builder.setMessage("You should grant the necessary to access the photos from the application setting");
                    builder.setPositiveButton("Go App Settings",((dialog, which) -> {

                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        Uri uri = Uri.parse("pakage:"+ getPackageName());
                        intent.setData(uri);
                        startActivity(intent);
                        dialog.dismiss();

                    }));
                    builder.setNegativeButton("Dismiss", ((dialog, which) -> {

                        dialog.dismiss();

                    }));

                    builder.create().show();
                }
            }

        });

    }

    public void shouldShowPermissionRationableIfNeeded() {

        ArrayList<String> deniedPermissions = new ArrayList<>();
        for (String permission : permisssionList) {

            if(ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
                deniedPermissions.add(permission);
            }

        }

        if (!deniedPermissions.isEmpty()) {
            Snackbar.make(constraintLayout, "Please grant necessary permission to add a photo", Snackbar.LENGTH_INDEFINITE)
                    .setAction("Ok", v -> {

                        permissionResultLauncher.launch(deniedPermissions.toArray(new String[0]));

                    }).show();
        }else {
            permissionResultLauncher.launch(permisssionList.toArray(new String[0]));
        }

    }

    public boolean haspermission() {
        for (String permission : permisssionList) {
            if (ContextCompat.checkSelfPermission(this,permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    public void openPhotoPicker() {
        Intent intent = new Intent(Intent.ACTION_PICK,MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        photoPickerResultLauncher.launch(intent);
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

                        ivAddImage.setImageBitmap(selectedImage);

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