package com.simats.eegfilterpro;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignalMetadataActivity extends AppCompatActivity {

    private int fileId = -1;
    private String filename;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signal_metadata);

        fileId = getIntent().getIntExtra("file_id", -1);
        filename = getIntent().getStringExtra("filename");

        Toolbar toolbar = findViewById(R.id.toolbarSignalMetadata);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        TextView samplingRateValue = findViewById(R.id.sampling_rate_value);
        TextView channelCountValue = findViewById(R.id.channel_count_value);
        EditText durationValue = findViewById(R.id.duration_value);
        Spinner referenceElectrodeSpinner = findViewById(R.id.reference_electrode_spinner);

        if (fileId != -1) {
            fetchMetadata(fileId, samplingRateValue, channelCountValue, durationValue);
        }

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.reference_electrodes, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        referenceElectrodeSpinner.setAdapter(adapter);

        Button confirmMetadataButton = findViewById(R.id.confirm_metadata_button);
        confirmMetadataButton.setOnClickListener(v -> {
            Intent intent = new Intent(SignalMetadataActivity.this, SignalQualityActivity.class);
            intent.putExtra("file_id", fileId);
            intent.putExtra("filename", filename);
            startActivity(intent);
        });
    }

    private void fetchMetadata(int fileId, TextView samplingRate, TextView channelCount, EditText duration) {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Extracting metadata...");
        progressDialog.show();

        RetrofitClient.getInstance().getApiService()
                .getMetadata(fileId)
                .enqueue(new Callback<ApiModels.MetadataResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.MetadataResponse> call,
                                           Response<ApiModels.MetadataResponse> response) {
                        progressDialog.dismiss();
                        if (response.isSuccessful() && response.body() != null) {
                            ApiModels.MetadataResponse info = response.body();
                            samplingRate.setText(String.format("%.1f Hz", info.samplingRate));
                            int chCount = info.channels != null ? info.channels.size() : info.nChannels;
                            channelCount.setText(String.valueOf(chCount));
                            duration.setText(String.format("%.1f", info.duration));
                        } else {
                            Toast.makeText(SignalMetadataActivity.this,
                                    "Failed to load metadata", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.MetadataResponse> call, Throwable t) {
                        progressDialog.dismiss();
                        Toast.makeText(SignalMetadataActivity.this,
                                "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}