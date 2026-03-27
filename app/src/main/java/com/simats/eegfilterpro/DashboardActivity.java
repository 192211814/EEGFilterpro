package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import androidx.cardview.widget.CardView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity implements FileAdapter.OnFileClickListener {

    private FileAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Wait to set adapter in onResume

        Button newProjectButton = findViewById(R.id.button7);
        newProjectButton.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, NewProjectActivity.class);
            startActivity(intent);
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_projects) {
                startActivity(new Intent(DashboardActivity.this, ProjectsActivity.class));
                return true;
            } else if (item.getItemId() == R.id.nav_profile) {
                startActivity(new Intent(DashboardActivity.this, ProfileActivity.class));
                return true;
            }
            return false;
        });

        ImageView settingsIcon = findViewById(R.id.settings_icon);
        settingsIcon.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        CardView digitalViewerCard = findViewById(R.id.card_digital_viewer);
        digitalViewerCard.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, DigitalSignalViewerActivity.class);
            startActivity(intent);
        });
    }

    private void loadSavedFiles() {
        List<String> files = com.simats.eegfilterpro.utils.StorageUtils.getSavedFiles(this);
        
        // Take up to 5 files to show in recent
        List<String> recentFiles = new ArrayList<>();
        int count = 0;
        for (String file : files) {
             if (count >= 5) break;
             recentFiles.add(file);
             count++;
        }
        
        adapter = new FileAdapter(recentFiles, this);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSavedFiles();
    }

    @Override
    public void onFileClick(String filename) {
        Intent intent = new Intent(this, SavedFileAnalysisActivity.class);
        intent.putExtra("filename", filename);
        startActivity(intent);
    }
}