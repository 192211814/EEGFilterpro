package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class LogoutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logout);

        Toolbar toolbar = findViewById(R.id.toolbarLogout);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        getSupportActionBar().setDisplayShowHomeEnabled(false);

        Button confirmLogoutButton = findViewById(R.id.confirm_logout_button_2);
        confirmLogoutButton.setOnClickListener(v -> {
            // Clear all session data on logout
            getSharedPreferences("ProfilePrefs", MODE_PRIVATE).edit().clear().apply();
            getSharedPreferences("AuthPrefs", MODE_PRIVATE).edit().clear().apply();
            com.simats.eegfilterpro.utils.StorageUtils.clearSavedFiles(this);

            Intent intent = new Intent(LogoutActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        Button returnToDashboardButton = findViewById(R.id.return_to_dashboard_button);
        returnToDashboardButton.setOnClickListener(v -> {
            finish();
        });

        LinearLayout settingsButton = findViewById(R.id.settings_button_logout);
        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(LogoutActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
    }
}