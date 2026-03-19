package com.simats.eegfilterpro;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProjectsActivity extends AppCompatActivity implements StudyAdapter.OnStudyDeleteListener {

    private RecyclerView recyclerView;
    private StudyAdapter adapter;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_projects);
        
        Toolbar toolbar = findViewById(R.id.toolbar2);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        recyclerView = findViewById(R.id.projectsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize with empty list
        List<Study> studyList = new ArrayList<>();
        adapter = new StudyAdapter(studyList, this);
        recyclerView.setAdapter(adapter);

        // Fetch projects from backend
        // Removed: loadUploadedFiles(); // Will be called in onResume


        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation_projects);
        bottomNavigationView.setSelectedItemId(R.id.nav_projects);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                startActivity(new Intent(ProjectsActivity.this, DashboardActivity.class));
                return true;
            } else if (item.getItemId() == R.id.nav_profile) {
                startActivity(new Intent(ProjectsActivity.this, ProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    private void loadUploadedFiles() {
        if (progressDialog != null && progressDialog.isShowing()) {
            return; // Already loading
        }

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading projects...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        RetrofitClient.getInstance().getApiService()
                .listProjects()
                .enqueue(new Callback<ApiModels.ProjectListResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.ProjectListResponse> call, Response<ApiModels.ProjectListResponse> response) {
                        if (progressDialog != null && progressDialog.isShowing()) {
                            progressDialog.dismiss();
                        }

                        if (response.isSuccessful() && response.body() != null) {
                            List<Study> projectList = new ArrayList<>();

                            for (ApiModels.ProjectInfo projectInfo : response.body().projects) {
                                // Convert project info to Study format for StudyAdapter
                                String creationDate = "Created: " + (projectInfo.createdAt != null ? projectInfo.createdAt.substring(0, 10) : "N/A");
                                projectList.add(new Study(projectInfo.id, projectInfo.name, creationDate));
                            }

                            // Update count label
                            android.widget.TextView projectCountTitle = findViewById(R.id.textView30);
                            if (projectCountTitle != null) {
                                projectCountTitle.setText(String.format(Locale.getDefault(), "All Projects (%d)", projectList.size()));
                            }

                            // Update adapter
                            adapter.updateData(projectList);

                            if (projectList.isEmpty()) {
                                Toast.makeText(ProjectsActivity.this, 
                                        "No projects created yet", 
                                        Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(ProjectsActivity.this,
                                    "Failed to load projects: " + response.message(),
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.ProjectListResponse> call, Throwable t) {
                        if (progressDialog != null && progressDialog.isShowing()) {
                            progressDialog.dismiss();
                        }
                        Toast.makeText(ProjectsActivity.this,
                                "Network error: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();

                        // Show empty state
                        adapter.updateData(new ArrayList<>());
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload files when returning to this activity
        loadUploadedFiles();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    public void onStudyDelete(Study study) {
        RetrofitClient.getInstance().getApiService()
                .deleteProject(study.getId())
                .enqueue(new Callback<ApiModels.ProjectResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.ProjectResponse> call, Response<ApiModels.ProjectResponse> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(ProjectsActivity.this, "Project deleted", Toast.LENGTH_SHORT).show();
                            loadUploadedFiles();
                        } else {
                            Toast.makeText(ProjectsActivity.this, "Delete failed", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.ProjectResponse> call, Throwable t) {
                        Toast.makeText(ProjectsActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
