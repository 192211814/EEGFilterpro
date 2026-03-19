package com.simats.eegfilterpro;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.google.android.material.button.MaterialButton;
import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * MultiChannelActivity provides a clinical-style visualization of multiple EEG channels.
 * Channels are vertically stacked with consistent spacing to allow simultaneous observation.
 */
public class MultiChannelActivity extends AppCompatActivity {

    private LineChart multiChannelChart;
    private ProgressBar loadingProgress;
    private MaterialButton btnNext;
    private TextView tvStatus;
    private int fileId = -1;
    
    // Vertical spacing between channels (in µV)
    private static final float CHANNEL_OFFSET = 200f;
    private List<String> channelNames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_multi_channel);

        fileId = getIntent().getIntExtra("file_id", -1);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        multiChannelChart = findViewById(R.id.multiChannelChart);
        loadingProgress = findViewById(R.id.loadingProgress);
        btnNext = findViewById(R.id.btnNext);
        tvStatus = findViewById(R.id.tvStatus);

        setupChart();

        if (fileId != -1) {
            fetchMultiChannelData();
        } else {
            Toast.makeText(this, "No Signal ID found", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnNext.setOnClickListener(v -> {
            // Step 1: Channel Selection Screen
            Intent intent = new Intent(this, SelectChannelsActivity.class);
            intent.putExtra("file_id", fileId);
            startActivity(intent);
        });
    }

    private void setupChart() {
        multiChannelChart.getDescription().setEnabled(false);
        multiChannelChart.setTouchEnabled(true);
        multiChannelChart.setDragEnabled(true);
        multiChannelChart.setScaleEnabled(true);
        multiChannelChart.setPinchZoom(true);
        multiChannelChart.setDrawGridBackground(true);
        multiChannelChart.setGridBackgroundColor(Color.parseColor("#FDFDFD"));
        multiChannelChart.getLegend().setEnabled(false);
        multiChannelChart.setNoDataText("Preparing high-fidelity EEG traces...");

        XAxis xAxis = multiChannelChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(true);
        xAxis.setGridColor(Color.parseColor("#E2E8F0"));
        xAxis.setTextColor(Color.parseColor("#64748B"));
        xAxis.setAxisLineWidth(1f);
        xAxis.setLabelCount(10);

        YAxis leftAxis = multiChannelChart.getAxisLeft();
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.parseColor("#E2E8F0"));
        leftAxis.setTextColor(Color.parseColor("#1E293B"));
        leftAxis.setTextSize(10f);
        leftAxis.setXOffset(10f);
        
        // Custom labels for Y-axis to show channel names
        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getAxisLabel(float value, AxisBase axis) {
                int index = Math.round(value / CHANNEL_OFFSET);
                if (index >= 0 && index < channelNames.size() && (value % CHANNEL_OFFSET) == 0) {
                    return channelNames.get(index);
                }
                return "";
            }
        });

        multiChannelChart.getAxisRight().setEnabled(false);
    }

    private void fetchMultiChannelData() {
        loadingProgress.setVisibility(View.VISIBLE);
        tvStatus.setText("Fetching multi-channel data...");

        RetrofitClient.getInstance().getApiService()
                .getMultiChannel(fileId)
                .enqueue(new Callback<ApiModels.MultiChannelResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.MultiChannelResponse> call, 
                                           Response<ApiModels.MultiChannelResponse> response) {
                        loadingProgress.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null) {
                            renderEEGTraces(response.body());
                        } else {
                            tvStatus.setText("Data load failed.");
                            Toast.makeText(MultiChannelActivity.this, "Failed to load EEG signals", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.MultiChannelResponse> call, Throwable t) {
                        loadingProgress.setVisibility(View.GONE);
                        tvStatus.setText("Network Error.");
                        Toast.makeText(MultiChannelActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void renderEEGTraces(ApiModels.MultiChannelResponse response) {
        Map<String, List<Double>> channels = response.channels;
        List<Double> times = response.times;

        if (channels == null || channels.isEmpty() || times == null) {
            tvStatus.setText("No data points available.");
            return;
        }

        List<ILineDataSet> dataSets = new ArrayList<>();
        channelNames.clear();
        
        // Sort channel names for consistent order (Fp1, Fp2, etc.)
        List<String> sortedLabels = new ArrayList<>(channels.keySet());
        Collections.sort(sortedLabels);
        
        int chCount = 0;
        for (String label : sortedLabels) {
            List<Double> values = channels.get(label);
            if (values == null) continue;

            channelNames.add(label);
            List<Entry> entries = new ArrayList<>();
            int points = Math.min(times.size(), values.size());

            // Add points with vertical offset
            float offset = chCount * CHANNEL_OFFSET;
            for (int i = 0; i < points; i++) {
                // Convert values from Volts to µV if they are small (standard for EEG)
                // Real EEG data usually ranges from -100 to 100 µV
                float val = values.get(i).floatValue();
                if (Math.abs(val) < 0.1) val *= 1e6; // Heuristic check for Volts vs µV
                
                entries.add(new Entry(times.get(i).floatValue(), val + offset));
            }

            LineDataSet dataSet = new LineDataSet(entries, label);
            dataSet.setDrawCircles(false);
            dataSet.setDrawValues(false);
            dataSet.setLineWidth(1.2f);
            dataSet.setColor(Color.parseColor("#2563EB")); // Professional dark blue
            dataSet.setMode(LineDataSet.Mode.LINEAR);
            
            dataSets.add(dataSet);
            chCount++;
        }

        LineData lineData = new LineData(dataSets);
        multiChannelChart.setData(lineData);

        // Configure axis range based on offsets
        multiChannelChart.getAxisLeft().setAxisMinimum(-CHANNEL_OFFSET / 2);
        multiChannelChart.getAxisLeft().setAxisMaximum((chCount - 0.5f) * CHANNEL_OFFSET);
        
        // Enable horizontal scrolling: show 5 seconds at a time
        multiChannelChart.setVisibleXRangeMaximum(5f); 
        multiChannelChart.moveViewToX(0f);
        
        multiChannelChart.invalidate();

        // Enable Next button
        btnNext.setEnabled(true);
        tvStatus.setText("Dynamic multi-channel rendering complete.");
        
        TextView tvFileInfo = findViewById(R.id.tvFileInfo);
        if (tvFileInfo != null) {
            tvFileInfo.setText("Channels: " + chCount + " | Length: " + times.get(times.size()-1) + "s");
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
