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

public class DashboardActivity extends AppCompatActivity implements ProjectAdapter.OnProjectDeleteListener {

    private ProjectAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<Project> projectList = new ArrayList<>();
        adapter = new ProjectAdapter(projectList, this);
        recyclerView.setAdapter(adapter);

        // loadRecentProjects(); // Will be called in onResume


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

    private void loadRecentProjects() {
        com.simats.eegfilterpro.api.RetrofitClient.getInstance().getApiService()
                .listProjects()
                .enqueue(new retrofit2.Callback<com.simats.eegfilterpro.api.ApiModels.ProjectListResponse>() {
                    @Override
                    public void onResponse(retrofit2.Call<com.simats.eegfilterpro.api.ApiModels.ProjectListResponse> call, 
                                           retrofit2.Response<com.simats.eegfilterpro.api.ApiModels.ProjectListResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Project> recentProjects = new ArrayList<>();
                            int count = 0;
                            for (com.simats.eegfilterpro.api.ApiModels.ProjectInfo info : response.body().projects) {
                                if (count >= 5) break;
                                // Use subject_id and session in metadata if available
                                String metadata = "ID: " + info.subjectId + " • " + info.session;
                                recentProjects.add(new Project(info.id, info.name, metadata));
                                count++;
                            }
                            adapter.updateData(recentProjects);
                        }
                    }

                    @Override
                    public void onFailure(retrofit2.Call<com.simats.eegfilterpro.api.ApiModels.ProjectListResponse> call, Throwable t) {
                        // Handle failure silently
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecentProjects();
    }

    @Override
    public void onProjectDelete(Project project) {
        com.simats.eegfilterpro.api.RetrofitClient.getInstance().getApiService()
                .deleteProject(project.getId())
                .enqueue(new retrofit2.Callback<com.simats.eegfilterpro.api.ApiModels.ProjectResponse>() {
                    @Override
                    public void onResponse(retrofit2.Call<com.simats.eegfilterpro.api.ApiModels.ProjectResponse> call, 
                                           retrofit2.Response<com.simats.eegfilterpro.api.ApiModels.ProjectResponse> response) {
                        if (response.isSuccessful()) {
                            android.widget.Toast.makeText(DashboardActivity.this, "Project deleted", android.widget.Toast.LENGTH_SHORT).show();
                            loadRecentProjects();
                        } else {
                            android.widget.Toast.makeText(DashboardActivity.this, "Delete failed", android.widget.Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(retrofit2.Call<com.simats.eegfilterpro.api.ApiModels.ProjectResponse> call, Throwable t) {
                        android.widget.Toast.makeText(DashboardActivity.this, "Error: " + t.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                    }
                });
    }
}