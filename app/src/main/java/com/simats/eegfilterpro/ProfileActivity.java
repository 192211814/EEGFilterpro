package com.simats.eegfilterpro;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import de.hdodenhof.circleimageview.CircleImageView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;

public class ProfileActivity extends AppCompatActivity {

    private static final int EDIT_PROFILE_REQUEST = 1;
    private CircleImageView profileImageView;
    private TextView profileNameTextView, profileDepartmentTextView, emailTextView, institutionTextView, roleTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        Toolbar toolbar = findViewById(R.id.toolbarProfile);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        profileImageView = findViewById(R.id.profile_image);
        profileNameTextView = findViewById(R.id.profile_name);
        profileDepartmentTextView = findViewById(R.id.profile_department);
        emailTextView = findViewById(R.id.email_text_view);
        institutionTextView = findViewById(R.id.institution_text_view);
        roleTextView = findViewById(R.id.role_text_view);

        loadProfileData();
        fetchProfileFromServer();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation_profile);
        bottomNavigationView.setSelectedItemId(R.id.nav_profile);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                startActivity(new Intent(ProfileActivity.this, DashboardActivity.class));
                return true;
            } else if (item.getItemId() == R.id.nav_projects) {
                startActivity(new Intent(ProfileActivity.this, ProjectsActivity.class));
                return true;
            }
            return false;
        });

        Button editProfileButton = findViewById(R.id.edit_profile_button);
        editProfileButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
            startActivityForResult(intent, EDIT_PROFILE_REQUEST);
        });

        Button privacyPolicyButton = findViewById(R.id.privacy_policy_button);
        privacyPolicyButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, PrivacyPolicyActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == EDIT_PROFILE_REQUEST && resultCode == RESULT_OK) {
            loadProfileData();
        }
    }

    private void fetchProfileFromServer() {
        com.simats.eegfilterpro.api.RetrofitClient.getInstance().getApiService().getProfile().enqueue(new retrofit2.Callback<com.simats.eegfilterpro.api.ApiModels.UpdateProfileResponse>() {
            @Override
            public void onResponse(retrofit2.Call<com.simats.eegfilterpro.api.ApiModels.UpdateProfileResponse> call, retrofit2.Response<com.simats.eegfilterpro.api.ApiModels.UpdateProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().user != null) {
                    com.simats.eegfilterpro.api.ApiModels.User user = response.body().user;
                    
                    // Update UI
                    profileNameTextView.setText(cleanString(user.name));
                    profileDepartmentTextView.setText(cleanString(user.department != null ? user.department : ""));
                    emailTextView.setText("Email\n" + cleanString(user.email));
                    institutionTextView.setText("Institution\n" + cleanString(user.institution != null ? user.institution : ""));
                    
                    // Update Image via Glide
                    if (user.profileImage != null && !user.profileImage.isEmpty()) {
                        String imageUrl = com.simats.eegfilterpro.api.RetrofitClient.BASE_URL + "static/" + user.profileImage;
                        String localPath = getSharedPreferences(EditProfileActivity.PROFILE_PREFS, MODE_PRIVATE)
                            .getString(EditProfileActivity.KEY_PROFILE_IMAGE_PATH, "");

                        com.bumptech.glide.RequestBuilder<android.graphics.drawable.Drawable> glideRequest = 
                            com.bumptech.glide.Glide.with(ProfileActivity.this)
                                .load(imageUrl)
                                .placeholder(profileImageView.getDrawable());
                                
                        if (!localPath.isEmpty() && new File(localPath).exists()) {
                            glideRequest = glideRequest.error(
                                com.bumptech.glide.Glide.with(ProfileActivity.this).load(new File(localPath))
                            );
                        }
                        
                        glideRequest.into(profileImageView);
                    }
                    
                    // Sync local prefs
                    getSharedPreferences(EditProfileActivity.PROFILE_PREFS, MODE_PRIVATE).edit()
                        .putString(EditProfileActivity.KEY_FIRST_NAME, user.name)
                        .putString(EditProfileActivity.KEY_EMAIL, user.email)
                        .putString(EditProfileActivity.KEY_INSTITUTION, user.institution)
                        .putString(EditProfileActivity.KEY_DEPARTMENT, user.department)
                        .apply();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.simats.eegfilterpro.api.ApiModels.UpdateProfileResponse> call, Throwable t) {
                android.util.Log.e("ProfileActivity", "Sync failed: " + t.getMessage());
            }
        });
    }

    private String cleanString(String value) {
        if (value == null) return "";
        return value.replace("\"", "").replace("\\", "");
    }

    private void loadProfileData() {
        SharedPreferences prefs = getSharedPreferences(EditProfileActivity.PROFILE_PREFS, MODE_PRIVATE);
        String name = prefs.getString(EditProfileActivity.KEY_FIRST_NAME, "User");
        profileNameTextView.setText(cleanString(name));
        profileDepartmentTextView.setText(cleanString(prefs.getString(EditProfileActivity.KEY_DEPARTMENT, "")));
        emailTextView.setText("Email\n" + cleanString(prefs.getString(EditProfileActivity.KEY_EMAIL, "")));
        institutionTextView.setText("Institution\n" + cleanString(prefs.getString(EditProfileActivity.KEY_INSTITUTION, "")));
        roleTextView.setText("Role\nResearcher");

        try {
            String path = prefs.getString(EditProfileActivity.KEY_PROFILE_IMAGE_PATH, "");
            if (!path.isEmpty()) {
                File f = new File(path);
                if (f.exists()) {
                    Bitmap b = BitmapFactory.decodeStream(new FileInputStream(f));
                    profileImageView.setImageBitmap(b);
                }
            }
        } catch (FileNotFoundException e) {
            android.util.Log.e("ProfileActivity", "Profile image not found", e);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
