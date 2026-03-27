package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.simats.eegfilterpro.utils.StorageUtils;

import java.util.Collections;
import java.util.List;

public class SavedFolderActivity extends AppCompatActivity implements FileAdapter.OnFileClickListener {

    private RecyclerView recyclerView;
    private FileAdapter adapter;
    private TextView emptyStateText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_folder);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView = findViewById(R.id.saved_files_recycler);
        emptyStateText = findViewById(R.id.empty_state_text);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        loadSavedFiles();

        findViewById(R.id.home_button).setOnClickListener(v -> {
            Intent intent = new Intent(SavedFolderActivity.this, DashboardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadSavedFiles() {
        List<String> files = StorageUtils.getSavedFiles(this);
        if (files.isEmpty()) {
            emptyStateText.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyStateText.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            adapter = new FileAdapter(files, this);
            recyclerView.setAdapter(adapter);
        }
    }

    @Override
    public void onFileClick(String filename) {
        // Open the final analysis report
        Intent intent = new Intent(this, SavedFileAnalysisActivity.class);
        intent.putExtra("filename", filename);
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
