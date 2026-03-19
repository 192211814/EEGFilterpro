package com.simats.eegfilterpro;

import android.app.ProgressDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UploadDataActivity extends AppCompatActivity {

    private TextView selectedFileName;
    private Button continueButton;
    private boolean isFileValid = false;
    private Uri selectedFileUri;
    private String uploadedFilename;
    private ProgressDialog progressDialog;
    private int projectId = -1;
    private RecyclerView recyclerView;
    private RecentFileAdapter adapter;
    private List<ApiModels.FileInfo> recentFiles = new ArrayList<>();

    private final ActivityResultLauncher<String[]> filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri != null) {
                    selectedFileUri = uri;
                    final int takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
                    getContentResolver().takePersistableUriPermission(selectedFileUri, takeFlags);

                    String fileName = getFileName(selectedFileUri);
                    selectedFileName.setText(fileName);
                    selectedFileName.setVisibility(View.VISIBLE);
                    isFileValid = checkFileExtension(fileName);
                    if (!isFileValid) {
                        Toast.makeText(this, "Please select a supported file (.edf, .bdf, .set, .event, .csv)", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    isFileValid = false;
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_data);

        projectId = getIntent().getIntExtra("PROJECT_ID", -1);

        Toolbar toolbar = findViewById(R.id.toolbar5);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        selectedFileName = findViewById(R.id.selected_file_name);
        continueButton = findViewById(R.id.continue_button);

        Button selectFileButton = findViewById(R.id.select_file_button);
        selectFileButton.setOnClickListener(v -> {
            filePickerLauncher.launch(new String[]{"*/*"});
        });

        recyclerView = findViewById(R.id.recent_files_recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecentFileAdapter(recentFiles, new RecentFileAdapter.OnFileClickListener() {
            @Override
            public void onFileClick(ApiModels.FileInfo file) {
                // Select this file
                uploadedFilename = file.filename;
                selectedFileName.setText(file.filename);
                selectedFileName.setVisibility(View.VISIBLE);
                isFileValid = true;
                
                Intent intent = new Intent(UploadDataActivity.this, ValidationActivity.class);
                intent.putExtra("filename", file.filename);
                intent.putExtra("isFileValid", true);
                intent.putExtra("file_id", file.id);
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(ApiModels.FileInfo file) {
                // Delete logic if needed
            }
        });
        recyclerView.setAdapter(adapter);

        fetchRecentFiles();

        continueButton.setOnClickListener(v -> {
            if (isFileValid && selectedFileUri != null) {
                uploadFileToBackend();
            } else {
                Toast.makeText(this, "Please select a valid supported file first", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex >= 0) {
                        result = cursor.getString(nameIndex);
                    }
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }

    private boolean checkFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return false;
        }
        String lowerCaseFileName = fileName.toLowerCase();
        return lowerCaseFileName.endsWith(".edf") || 
               lowerCaseFileName.endsWith(".bdf") || 
               lowerCaseFileName.endsWith(".set") ||
               lowerCaseFileName.endsWith(".event") ||
               lowerCaseFileName.endsWith(".csv") ||
               lowerCaseFileName.endsWith(".cnt");
    }

    private void uploadFileToBackend() {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Uploading file...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        try {
            // Create temp file from URI
            InputStream inputStream = getContentResolver().openInputStream(selectedFileUri);
            File tempFile = new File(getCacheDir(), getFileName(selectedFileUri));
            FileOutputStream outputStream = new FileOutputStream(tempFile);

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            outputStream.close();
            inputStream.close();

            // Create multipart request
            String mimeType = getContentResolver().getType(selectedFileUri);
            if (mimeType == null) {
                mimeType = "application/octet-stream";
            }
            RequestBody requestFile = RequestBody.create(MediaType.parse(mimeType), tempFile);
            MultipartBody.Part filePart = MultipartBody.Part.createFormData("file", tempFile.getName(), requestFile);

            Integer pId = projectId != -1 ? projectId : null;

            // Make API call
            RetrofitClient.getInstance().getApiService()
                    .uploadFile(filePart, pId)
                    .enqueue(new Callback<ApiModels.UploadResponse>() {
                        @Override
                        public void onResponse(Call<ApiModels.UploadResponse> call, Response<ApiModels.UploadResponse> response) {
                            progressDialog.dismiss();
                            tempFile.delete(); // Clean up temp file

                            if (response.isSuccessful() && response.body() != null) {
                                ApiModels.UploadResponse uploadResponse = response.body();
                                uploadedFilename = uploadResponse.filename;

                                Toast.makeText(UploadDataActivity.this,
                                        "File uploaded successfully: " + uploadResponse.rows + " rows",
                                        Toast.LENGTH_LONG).show();

                                // Navigate to validation activity
                                Intent intent = new Intent(UploadDataActivity.this, ValidationActivity.class);
                                intent.putExtra("filename", uploadedFilename);
                                intent.putExtra("isFileValid", true);
                                intent.putExtra("file_id", uploadResponse.fileId);
                                startActivity(intent);
                            } else {
                                Toast.makeText(UploadDataActivity.this,
                                        "Upload failed: " + response.message(),
                                        Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<ApiModels.UploadResponse> call, Throwable t) {
                            progressDialog.dismiss();
                            tempFile.delete(); // Clean up temp file
                            Toast.makeText(UploadDataActivity.this,
                                    "Upload error: " + t.getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    });

        } catch (Exception e) {
            progressDialog.dismiss();
            Toast.makeText(this, "Error preparing file: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    private void fetchRecentFiles() {
        Integer pId = projectId != -1 ? projectId : null;
        RetrofitClient.getInstance().getApiService().listFiles(pId).enqueue(new Callback<ApiModels.FileListResponse>() {
            @Override
            public void onResponse(Call<ApiModels.FileListResponse> call, Response<ApiModels.FileListResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    recentFiles = response.body().files;
                    adapter.updateList(recentFiles);
                }
            }

            @Override
            public void onFailure(Call<ApiModels.FileListResponse> call, Throwable t) {
                android.util.Log.e("UploadDataActivity", "Error fetching files", t);
            }
        });
    }
}
