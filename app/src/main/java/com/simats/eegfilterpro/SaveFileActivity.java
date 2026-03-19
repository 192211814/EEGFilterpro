package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class SaveFileActivity extends AppCompatActivity {

    private int fileId = -1;
    private com.google.android.material.button.MaterialButtonToggleGroup formatToggle;
    private android.widget.TextView locationPath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_save_file);

        fileId = getIntent().getIntExtra("file_id", -1);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        formatToggle = findViewById(R.id.format_toggle_group);
        locationPath = findViewById(R.id.location_path);

        // Step 14: Save Filtered File
        findViewById(R.id.save_to_device_button).setOnClickListener(v -> {
            String format = getSelectedFormat();
            String name = "EEG_Filtered_" + System.currentTimeMillis() + format;
            
            android.app.ProgressDialog pd = new android.app.ProgressDialog(this);
            pd.setMessage("Exporting " + format + "...");
            pd.show();
            
            com.simats.eegfilterpro.utils.ProcessingAlertManager.showStartAlert(this, "File Export (" + format.toUpperCase() + ")");
            com.simats.eegfilterpro.utils.ProcessingAlertManager.showProgressAlert(this, "File Export", 40);

            // Simulate save
            new android.os.Handler().postDelayed(() -> {
                com.simats.eegfilterpro.utils.ProcessingAlertManager.showProgressAlert(this, "File Export", 80);
                new android.os.Handler().postDelayed(() -> {
                    pd.dismiss();
                    com.simats.eegfilterpro.utils.ProcessingAlertManager.showCompletionAlert(this, "File Export (" + format.toUpperCase() + ")");
                    android.widget.Toast.makeText(this, 
                        "Successfully saved: " + name + "\nPath: " + locationPath.getText(), 
                        android.widget.Toast.LENGTH_LONG).show();
                    
                    // Final Step: Ask if user wants to go to Home or Stay
                    new android.app.AlertDialog.Builder(this)
                        .setTitle("Save Complete")
                        .setMessage("File has been saved to your device. Would you like to process another file?")
                        .setPositiveButton("Process New", (dialog, which) -> {
                            Intent intent = new Intent(SaveFileActivity.this, ValidationActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            startActivity(intent);
                        })
                        .setNegativeButton("View Folder", null)
                        .show();
                }, 700);
            }, 800);
        });

        Button confirmLogoutButton = findViewById(R.id.confirm_logout_button);
        confirmLogoutButton.setOnClickListener(v -> {
            Intent intent = new Intent(SaveFileActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private String getSelectedFormat() {
        int id = formatToggle.getCheckedButtonId();
        if (id == R.id.button_csv) return ".csv";
        if (id == R.id.button_mat) return ".mat";
        return ".edf";
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.save_file_menu, menu);
        return true;
    }
}
