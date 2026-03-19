package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar_settings);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        TextView editProfile = findViewById(R.id.setting_edit_profile);
        editProfile.setOnClickListener(v -> startActivity(new Intent(this, EditProfileActivity.class)));

        TextView changePassword = findViewById(R.id.setting_change_password);
        changePassword.setOnClickListener(v -> startActivity(new Intent(this, ResetPasswordActivity.class)));

        TextView privacyPolicy = findViewById(R.id.setting_privacy_policy);
        privacyPolicy.setOnClickListener(v -> startActivity(new Intent(this, PrivacyPolicyActivity.class)));

        TextView logout = findViewById(R.id.setting_logout);
        logout.setOnClickListener(v -> startActivity(new Intent(this, LogoutActivity.class)));

        TextView deleteAccount = findViewById(R.id.setting_delete_account);
        deleteAccount.setOnClickListener(v -> startActivity(new Intent(this, DeleteAccountActivity.class)));
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
