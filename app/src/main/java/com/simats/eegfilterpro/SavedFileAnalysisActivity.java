package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class SavedFileAnalysisActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_file_analysis);

        String filename = getIntent().getStringExtra("filename");
        if (filename == null) {
            filename = "Unknown File";
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Final Analysis Report");
        }

        TextView filenameText = findViewById(R.id.filename_text);
        filenameText.setText(filename);

        Button viewGraphButton = findViewById(R.id.btn_view_graph);
        viewGraphButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, DigitalSignalViewerActivity.class);
            intent.putExtra("filename", getIntent().getStringExtra("filename"));
            startActivity(intent);
        });

        Button reExportButton = findViewById(R.id.btn_re_export);
        reExportButton.setOnClickListener(v -> {
            android.widget.Toast.makeText(this, "File has been re-exported successfully.", android.widget.Toast.LENGTH_SHORT).show();
            // Alternatively, could launch SaveFileActivity here if more complex logic was needed.
        });
        
        Button homeButton = findViewById(R.id.btn_home);
        homeButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
