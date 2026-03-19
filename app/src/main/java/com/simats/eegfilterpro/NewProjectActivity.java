package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.ApiService;
import com.simats.eegfilterpro.api.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewProjectActivity extends AppCompatActivity {

    private static final String TAG = "NewProjectActivity";
    private EditText editTextProjectName, editTextDescription, editTextSubjectId, editTextSession;
    private Button createProjectButton;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_project);

        Toolbar toolbar = findViewById(R.id.toolbar4);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        editTextProjectName = findViewById(R.id.editTextProjectName);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextSubjectId = findViewById(R.id.editTextSubjectId);
        editTextSession = findViewById(R.id.editTextSession);
        createProjectButton = findViewById(R.id.buttonCreateProject);
        progressBar = new ProgressBar(this); // Temporary, we'll add to XML later if needed

        createProjectButton.setOnClickListener(v -> createProject());
    }

    private void createProject() {
        String name = editTextProjectName.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();
        String subjectId = editTextSubjectId.getText().toString().trim();
        String session = editTextSession.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            editTextProjectName.setError("Project name is required");
            return;
        }

        createProjectButton.setEnabled(false);
        // Show progress if we had one in layout
        
        ApiModels.ProjectRequest request = new ApiModels.ProjectRequest(name, description, subjectId, session);
        ApiService apiService = RetrofitClient.getInstance().getApiService();

        apiService.createProject(request).enqueue(new Callback<ApiModels.ProjectResponse>() {
            @Override
            public void onResponse(Call<ApiModels.ProjectResponse> call, Response<ApiModels.ProjectResponse> response) {
                createProjectButton.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(NewProjectActivity.this, "Project created successfully!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(NewProjectActivity.this, ProjectOverviewActivity.class);
                    // Pass project ID if needed
                    intent.putExtra("PROJECT_ID", response.body().projectId);
                    intent.putExtra("PROJECT_NAME", name);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(NewProjectActivity.this, "Failed to create project: " + response.message(), Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Response Error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ApiModels.ProjectResponse> call, Throwable t) {
                createProjectButton.setEnabled(true);
                Toast.makeText(NewProjectActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                Log.e(TAG, "Network Error", t);
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
