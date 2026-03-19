package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ProjectOverviewActivity extends AppCompatActivity {

    private int projectId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_overview);

        projectId = getIntent().getIntExtra("PROJECT_ID", -1);

        Toolbar toolbar = findViewById(R.id.toolbar3);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        Button startAnalysisButton = findViewById(R.id.button_start_analysis);
        startAnalysisButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProjectOverviewActivity.this, UploadDataActivity.class);
            intent.putExtra("PROJECT_ID", projectId);
            startActivity(intent);
        });

        Button settingsButton = findViewById(R.id.button_settings);
        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProjectOverviewActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
