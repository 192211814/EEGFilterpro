package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.simats.eegfilterpro.api.ApiClient;
import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.ApiService;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button getStartedButton = findViewById(R.id.button);
        getStartedButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        uploadFile();
    }

    private void uploadFile() {
        File file = createDummyFile();
        if (file == null) {
            return;
        }

        ApiService apiService = ApiClient.getClient().create(ApiService.class);

        RequestBody requestFile = RequestBody.create(MediaType.parse("multipart/form-data"), file);
        MultipartBody.Part body = MultipartBody.Part.createFormData("file", file.getName(), requestFile);

        // Fixed: Passing null for projectId as it is optional or not available here
        Call<ApiModels.UploadResponse> call = apiService.uploadFile(body, null);
        call.enqueue(new Callback<ApiModels.UploadResponse>() {
            @Override
            public void onResponse(Call<ApiModels.UploadResponse> call, Response<ApiModels.UploadResponse> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Response: " + response.body().message);
                } else {
                    Log.e(TAG, "Upload failed: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ApiModels.UploadResponse> call, Throwable t) {
                Log.e(TAG, "Upload error", t);
            }
        });
    }

    private File createDummyFile() {
        try {
            File file = new File(getCacheDir(), "dummy.txt");
            FileWriter writer = new FileWriter(file);
            writer.append("This is a dummy file.");
            writer.flush();
            writer.close();
            return file;
        } catch (IOException e) {
            Log.e(TAG, "Error creating dummy file", e);
            return null;
        }
    }
}
