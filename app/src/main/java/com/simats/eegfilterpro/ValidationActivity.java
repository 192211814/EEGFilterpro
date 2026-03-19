package com.simats.eegfilterpro;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ValidationActivity extends AppCompatActivity {

    private String filename;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_validation);

        Toolbar toolbar = findViewById(R.id.toolbarValidation);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        ImageView validationIcon = findViewById(R.id.validation_icon);
        TextView validationStatusText = findViewById(R.id.validation_status_text);
        TextView validationMessageText = findViewById(R.id.validation_message_text);
        TextView tvFilename = findViewById(R.id.tv_filename);
        TextView tvFormat = findViewById(R.id.tv_format);
        TextView tvSize = findViewById(R.id.tv_size);
        TextView tvIntegrity = findViewById(R.id.tv_integrity);
        Button actionButton = findViewById(R.id.action_button);



        boolean isFileValid = getIntent().getBooleanExtra("isFileValid", false);
        filename = getIntent().getStringExtra("filename");

        if (isFileValid && filename != null) {
            tvFilename.setText(filename);
            // Fetch file info from backend
            fetchFileInfo(filename, validationIcon, validationStatusText, validationMessageText, tvFormat, tvSize, tvIntegrity, actionButton);
        } else {
            validationIcon.setImageResource(R.drawable.ic_cancel);
            validationIcon.setColorFilter(ContextCompat.getColor(this, android.R.color.holo_red_dark));
            validationStatusText.setText("Invalid Format");
            validationMessageText.setText("The selected file format is not supported or the file name is missing.");
            actionButton.setText("Go Back");
            actionButton.setOnClickListener(v -> onBackPressed());
        }
    }

    private void fetchFileInfo(String filename, ImageView validationIcon, TextView validationStatusText, 
                               TextView validationMessageText, TextView tvFormat, TextView tvSize, 
                               TextView tvIntegrity, Button actionButton) {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Validating file...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        RetrofitClient.getInstance().getApiService()
                .analyzeFile(filename)
                .enqueue(new Callback<ApiModels.AnalysisResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.AnalysisResponse> call, Response<ApiModels.AnalysisResponse> response) {
                        progressDialog.dismiss();

                        if (response.isSuccessful() && response.body() != null) {
                            ApiModels.AnalysisResponse fileInfo = response.body();

                            validationIcon.setImageResource(R.drawable.ic_check_circle);
                            validationIcon.setColorFilter(ContextCompat.getColor(ValidationActivity.this, android.R.color.holo_green_dark));
                            validationStatusText.setText("Valid Format");
                            
                            if (fileInfo.fileType != null) tvFormat.setText(fileInfo.fileType);
                            if (fileInfo.sizeText != null) tvSize.setText(fileInfo.sizeText);
                            if (fileInfo.integrity != null) tvIntegrity.setText(fileInfo.integrity);

                            validationMessageText.setText("File verified successfully! Matching EEG structure.");
                            
                            actionButton.setText("Proceed to Metadata");
                            actionButton.setOnClickListener(v -> {
                                Intent intent = new Intent(ValidationActivity.this, SignalMetadataActivity.class);
                                intent.putExtra("filename", filename);
                                intent.putExtra("file_id", getIntent().getIntExtra("file_id", -1));
                                startActivity(intent);
                            });

                        } else {
                            showError(validationIcon, validationStatusText, validationMessageText, actionButton,
                                    "Failed to validate file: " + response.message());
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.AnalysisResponse> call, Throwable t) {
                        progressDialog.dismiss();
                        showError(validationIcon, validationStatusText, validationMessageText, actionButton,
                                "Network error: " + t.getMessage());
                    }
                });
    }

    private void showError(ImageView validationIcon, TextView validationStatusText, 
                          TextView validationMessageText, Button actionButton, String errorMessage) {
        validationIcon.setImageResource(R.drawable.ic_cancel);
        validationIcon.setColorFilter(ContextCompat.getColor(this, android.R.color.holo_red_dark));
        validationStatusText.setText("Validation Failed");
        validationMessageText.setText(errorMessage);
        actionButton.setText("Go Back");
        actionButton.setOnClickListener(v -> onBackPressed());
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
