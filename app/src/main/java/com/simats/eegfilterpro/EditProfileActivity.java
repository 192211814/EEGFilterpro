package com.simats.eegfilterpro;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileActivity extends AppCompatActivity {

    private static final String TAG = "EditProfileActivity";
    private static final int REQUEST_CAMERA_PERMISSION = 101;
    private static final int REQUEST_GALLERY_PERMISSION = 103;
    private static final int REQUEST_IMAGE_CAPTURE = 102;
    private static final int REQUEST_IMAGE_PICK = 104;
    public static final String PROFILE_PREFS = "ProfilePrefs";

    public static final String KEY_FIRST_NAME = "firstName";
    public static final String KEY_EMAIL = "email";
    public static final String KEY_INSTITUTION = "institution";
    public static final String KEY_DEPARTMENT = "department";
    public static final String KEY_PROFILE_IMAGE_PATH = "profile_image_path";

    private CircleImageView profileImageView;
    private Bitmap imageBitmap;
    private ProgressDialog progressDialog;

    private TextInputEditText nameEditText, emailEditText, institutionEditText, departmentEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        Toolbar toolbar = findViewById(R.id.toolbarEditProfile);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        profileImageView = findViewById(R.id.profile_image_edit);
        nameEditText = findViewById(R.id.name_edit_text);
        emailEditText = findViewById(R.id.email_edit_text);
        institutionEditText = findViewById(R.id.institution_edit_text);
        departmentEditText = findViewById(R.id.department_edit_text);

        loadProfileData();
        fetchProfileFromServer();

        profileImageView.setOnClickListener(v -> showImageChooserDialog());

        Button saveChangesButton = findViewById(R.id.save_changes_button);
        saveChangesButton.setOnClickListener(v -> {
            updateProfileApi();
        });
    }

    private void showImageChooserDialog() {
        String[] options = {"Take Photo", "Choose from Gallery", "Cancel"};
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Select Profile Image");
        builder.setItems(options, (dialog, item) -> {
            if (options[item].equals("Take Photo")) {
                checkCameraPermission();
            } else if (options[item].equals("Choose from Gallery")) {
                checkGalleryPermission();
            } else {
                dialog.dismiss();
            }
        });
        builder.show();
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        } else {
            openCamera();
        }
    }

    private void checkGalleryPermission() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_MEDIA_IMAGES}, REQUEST_GALLERY_PERMISSION);
            } else {
                openGallery();
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_GALLERY_PERMISSION);
            } else {
                openGallery();
            }
        }
    }

    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_IMAGE_PICK);
    }

    private String cleanString(String value) {
        if (value == null) return "";
        return value.replace("\"", "").replace("\\", "");
    }

    private void loadProfileData() {
        SharedPreferences prefs = getSharedPreferences(PROFILE_PREFS, MODE_PRIVATE);
        nameEditText.setText(cleanString(prefs.getString(KEY_FIRST_NAME, "Sarah Miller")));
        emailEditText.setText(cleanString(prefs.getString(KEY_EMAIL, "s.miller@hospital.org")));
        institutionEditText.setText(cleanString(prefs.getString(KEY_INSTITUTION, "General Research Hospital")));
        departmentEditText.setText(cleanString(prefs.getString(KEY_DEPARTMENT, "Neuroscience")));
        
        try {
            String path = prefs.getString(KEY_PROFILE_IMAGE_PATH, "");
            if (!path.isEmpty()) {
                File f = new File(path);
                if (f.exists()) {
                    Bitmap b = BitmapFactory.decodeStream(new FileInputStream(f));
                    profileImageView.setImageBitmap(b);
                }
            }
        } catch (FileNotFoundException e) {
            Log.e(TAG, "Profile image not found", e);
        }
    }

    private void fetchProfileFromServer() {
        RetrofitClient.getInstance().getApiService().getProfile().enqueue(new Callback<ApiModels.UpdateProfileResponse>() {
            @Override
            public void onResponse(Call<ApiModels.UpdateProfileResponse> call, Response<ApiModels.UpdateProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().user != null) {
                    ApiModels.User user = response.body().user;
                    nameEditText.setText(cleanString(user.name));
                    emailEditText.setText(cleanString(user.email));
                    institutionEditText.setText(cleanString(user.institution != null ? user.institution : ""));
                    departmentEditText.setText(cleanString(user.department != null ? user.department : ""));
                    
                    // Update local prefs with fresh data
                    getSharedPreferences(PROFILE_PREFS, MODE_PRIVATE).edit()
                        .putString(KEY_FIRST_NAME, user.name)
                        .putString(KEY_EMAIL, user.email)
                        .putString(KEY_INSTITUTION, user.institution)
                        .putString(KEY_DEPARTMENT, user.department)
                        .apply();
                }
            }

            @Override
            public void onFailure(Call<ApiModels.UpdateProfileResponse> call, Throwable t) {
                Log.e(TAG, "Failed to fetch profile: " + t.getMessage());
            }
        });
    }

    private void updateProfileApi() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String institution = institutionEditText.getText().toString().trim();
        String department = departmentEditText.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Updating profile...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        Log.d(TAG, "Updating profile: " + email);

        // Handle profile image if available
        okhttp3.MultipartBody.Part imagePart = null;
        if (imageBitmap != null) {
            File imageFile = saveBitmapToFile(imageBitmap);
            if (imageFile != null) {
                okhttp3.RequestBody requestFile = okhttp3.RequestBody.create(okhttp3.MediaType.parse("image/jpeg"), imageFile);
                imagePart = okhttp3.MultipartBody.Part.createFormData("profile_image", imageFile.getName(), requestFile);
            }
        }

        // NOTE: If you still get a validation error, please restart your FastAPI backend server
        RetrofitClient.getInstance().getApiService().updateProfile(
                name, email, "", institution, department, imagePart
        ).enqueue(new Callback<ApiModels.UpdateProfileResponse>() {
            @Override
            public void onResponse(Call<ApiModels.UpdateProfileResponse> call, Response<ApiModels.UpdateProfileResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "Profile updated successfully: " + response.code());
                    saveProfileDataLocally();
                    Toast.makeText(EditProfileActivity.this, "Profile Updated Successfully", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    String errorMsg = "Update Failed";
                    try {
                        if (response.errorBody() != null) {
                            errorMsg += ": " + response.errorBody().string();
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    Log.e(TAG, "Update failed: " + response.code() + " " + errorMsg);
                    Toast.makeText(EditProfileActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiModels.UpdateProfileResponse> call, Throwable t) {
                progressDialog.dismiss();
                Log.e(TAG, "API Error: " + t.getMessage(), t);
                Toast.makeText(EditProfileActivity.this, "Network Error. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private File saveBitmapToFile(Bitmap bitmap) {
        ContextWrapper cw = new ContextWrapper(getApplicationContext());
        File directory = cw.getDir("imageDir", Context.MODE_PRIVATE);
        File mypath = new File(directory, "temp_profile.jpg");

        try (FileOutputStream fos = new FileOutputStream(mypath)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            return mypath;
        } catch (IOException e) {
            Log.e(TAG, "Error saving bitmap to file", e);
            return null;
        }
    }

    private void saveProfileDataLocally() {
        SharedPreferences.Editor editor = getSharedPreferences(PROFILE_PREFS, MODE_PRIVATE).edit();
        editor.putString(KEY_FIRST_NAME, nameEditText.getText().toString());
        editor.putString(KEY_EMAIL, emailEditText.getText().toString());
        editor.putString(KEY_INSTITUTION, institutionEditText.getText().toString());
        editor.putString(KEY_DEPARTMENT, departmentEditText.getText().toString());
        editor.apply();

        if (imageBitmap != null) {
            saveImageToInternalStorage(imageBitmap);
        }
    }
    
    private void saveImageToInternalStorage(Bitmap bitmapImage) {
        ContextWrapper cw = new ContextWrapper(getApplicationContext());
        File directory = cw.getDir("imageDir", Context.MODE_PRIVATE);
        File mypath = new File(directory, "profile.jpg");

        try (FileOutputStream fos = new FileOutputStream(mypath)) {
            bitmapImage.compress(Bitmap.CompressFormat.PNG, 100, fos);
            getSharedPreferences(PROFILE_PREFS, MODE_PRIVATE).edit().putString(KEY_PROFILE_IMAGE_PATH, mypath.getAbsolutePath()).apply();
        } catch (IOException e) {
            Log.e(TAG, "Error saving image", e);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (requestCode == REQUEST_CAMERA_PERMISSION) {
                openCamera();
            } else if (requestCode == REQUEST_GALLERY_PERMISSION) {
                openGallery();
            }
        } else {
            Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == REQUEST_IMAGE_CAPTURE) {
                Bundle extras = data.getExtras();
                if (extras != null) {
                    imageBitmap = (Bitmap) extras.get("data");
                    profileImageView.setImageBitmap(imageBitmap);
                    saveImageToInternalStorage(imageBitmap); // Save immediately
                }
            } else if (requestCode == REQUEST_IMAGE_PICK) {
                android.net.Uri selectedImage = data.getData();
                if (selectedImage != null) {
                    try {
                        imageBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), selectedImage);
                        profileImageView.setImageBitmap(imageBitmap);
                        saveImageToInternalStorage(imageBitmap); // Save immediately
                    } catch (IOException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    }


    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
