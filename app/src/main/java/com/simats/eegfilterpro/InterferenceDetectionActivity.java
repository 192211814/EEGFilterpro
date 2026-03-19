package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.simats.eegfilterpro.api.RetrofitClient;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InterferenceDetectionActivity extends AppCompatActivity {

    private int fileId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_interference_detection);

        fileId = getIntent().getIntExtra("file_id", -1);

        Toolbar toolbar = findViewById(R.id.toolbarInterference);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Detect interference from backend
        if (fileId != -1) {
            RetrofitClient.getInstance().getApiService()
                    .detectInterference(fileId)
                    .enqueue(new Callback<Map<String, Boolean>>() {
                        @Override
                        public void onResponse(Call<Map<String, Boolean>> call,
                                               Response<Map<String, Boolean>> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                Map<String, Boolean> result = response.body();
                                boolean has50 = result.containsKey("50Hz") && result.get("50Hz");
                                boolean has60 = result.containsKey("60Hz") && result.get("60Hz");
                                String msg = "";
                                if (has50) msg += "50Hz powerline detected! ";
                                if (has60) msg += "60Hz powerline detected! ";
                                if (!has50 && !has60) msg = "No powerline interference detected.";
                                Toast.makeText(InterferenceDetectionActivity.this,
                                        msg, Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Map<String, Boolean>> call, Throwable t) {
                            // Silent fail - user can still proceed
                        }
                    });
        }

        Button configureNotchFilterButton = findViewById(R.id.configure_notch_filter_button);
        configureNotchFilterButton.setText("Select Filter Type");
        configureNotchFilterButton.setOnClickListener(v -> {
            Intent intent = new Intent(InterferenceDetectionActivity.this, SelectFilterTypeActivity.class);
            intent.putExtra("file_id", fileId);
            startActivity(intent);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}