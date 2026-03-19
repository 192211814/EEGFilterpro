package com.simats.eegfilterpro;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignalQualityActivity extends AppCompatActivity {

    private int fileId = -1;
    private String filename;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signal_quality);

        fileId = getIntent().getIntExtra("file_id", -1);
        filename = getIntent().getStringExtra("filename");

        Toolbar toolbar = findViewById(R.id.toolbarSignalQuality);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        RecyclerView channelQualityRecyclerView = findViewById(R.id.channel_quality_recycler_view);
        channelQualityRecyclerView.setLayoutManager(new GridLayoutManager(this, 4));

        List<ChannelQuality> channelQualityList = new ArrayList<>();
        ChannelQualityAdapter adapter = new ChannelQualityAdapter(channelQualityList);
        channelQualityRecyclerView.setAdapter(adapter);

        if (fileId != -1) {
            fetchQuality(fileId, channelQualityList, adapter);
        } else {
            updateLegendCounts(channelQualityList);
        }

        Button proceedToFilterButton = findViewById(R.id.proceed_to_filter_button);
        proceedToFilterButton.setOnClickListener(v -> {
            Intent intent = new Intent(SignalQualityActivity.this, RawSignalPreviewActivity.class);
            intent.putExtra("file_id", fileId);
            intent.putExtra("filename", filename);
            startActivity(intent);
        });
    }

    private void fetchQuality(int fileId, List<ChannelQuality> list, ChannelQualityAdapter adapter) {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Analyzing signal quality...");
        progressDialog.show();

        RetrofitClient.getInstance().getApiService()
                .getQuality(fileId)
                .enqueue(new Callback<ApiModels.QualityResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.QualityResponse> call,
                                           Response<ApiModels.QualityResponse> response) {
                        progressDialog.dismiss();
                        if (response.isSuccessful() && response.body() != null) {
                            ApiModels.QualityResponse quality = response.body();
                            list.clear();

                            if (quality.channels != null) {
                                for (Map.Entry<String, ApiModels.ChannelLevel> entry :
                                        quality.channels.entrySet()) {
                                    String chName = entry.getKey();
                                    String status = entry.getValue().status;

                                    ChannelQuality.Quality qType = ChannelQuality.Quality.GOOD;
                                    if ("Bad".equalsIgnoreCase(status)
                                            || "Severe".equalsIgnoreCase(status)) {
                                        qType = ChannelQuality.Quality.SEVERE;
                                    } else if ("Noisy".equalsIgnoreCase(status)
                                            || "Moderate".equalsIgnoreCase(status)) {
                                        qType = ChannelQuality.Quality.MODERATE;
                                    }
                                    list.add(new ChannelQuality(chName, qType));
                                }
                            }
                            adapter.notifyDataSetChanged();
                            updateLegendCounts(list);
                        } else {
                            Toast.makeText(SignalQualityActivity.this,
                                    "Failed to analyze quality", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.QualityResponse> call, Throwable t) {
                        progressDialog.dismiss();
                        Toast.makeText(SignalQualityActivity.this,
                                "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateLegendCounts(List<ChannelQuality> list) {
        int good = 0, moderate = 0, severe = 0;
        for (ChannelQuality cq : list) {
            switch (cq.getQuality()) {
                case GOOD: good++; break;
                case MODERATE: moderate++; break;
                case SEVERE: severe++; break;
            }
        }

        TextView goodText = findViewById(R.id.count_good_text);
        TextView moderateText = findViewById(R.id.count_moderate_text);
        TextView severeText = findViewById(R.id.count_severe_text);

        goodText.setText("Good Signal (" + good + ")");
        moderateText.setText("Moderate Noise (" + moderate + ")");
        severeText.setText("Severe Artifacts (" + severe + ")");
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
