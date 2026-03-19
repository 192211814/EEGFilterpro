package com.simats.eegfilterpro;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;

import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RawSignalPreviewActivity extends AppCompatActivity {

    private LineChart lineChart;
    private int fileId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_raw_signal_preview);

        fileId = getIntent().getIntExtra("file_id", -1);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        lineChart = findViewById(R.id.line_chart);
        setupChart();

        // Fetch real data from backend
        if (fileId != -1) {
            fetchRawPreview();
        } else {
            loadMockEegData();
        }

        Button analyzeNoiseButton = findViewById(R.id.analyze_noise_button);
        analyzeNoiseButton.setText("View Multi-Channel EEG");
        analyzeNoiseButton.setOnClickListener(v -> {
            Intent intent = new Intent(RawSignalPreviewActivity.this, MultiChannelActivity.class);
            intent.putExtra("file_id", fileId);
            startActivity(intent);
        });

    }

    private void fetchRawPreview() {
        ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("Loading raw signal...");
        pd.show();

        RetrofitClient.getInstance().getApiService()
                .getRawPreview(fileId, null)
                .enqueue(new Callback<ApiModels.RawPreviewResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.RawPreviewResponse> call,
                                           Response<ApiModels.RawPreviewResponse> response) {
                        pd.dismiss();
                        if (response.isSuccessful() && response.body() != null) {
                            displayRealData(response.body());
                        } else {
                            Toast.makeText(RawSignalPreviewActivity.this,
                                    "Failed to load preview, showing sample data", Toast.LENGTH_SHORT).show();
                            loadMockEegData();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.RawPreviewResponse> call, Throwable t) {
                        pd.dismiss();
                        Toast.makeText(RawSignalPreviewActivity.this,
                                "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        loadMockEegData();
                    }
                });
    }

    private void displayRealData(ApiModels.RawPreviewResponse preview) {
        List<Entry> entries = new ArrayList<>();
        List<Double> times = preview.times;
        List<Double> data = preview.data;

        if (times == null || data == null || data.isEmpty()) {
            loadMockEegData();
            return;
        }

        // Convert from Volts to µV for display
        for (int i = 0; i < Math.min(times.size(), data.size()); i++) {
            float timeMs = (float) (times.get(i) * 1000.0); // seconds → ms
            float valueUv = (float) (data.get(i) * 1e6);      // volts → µV
            entries.add(new Entry(timeMs, valueUv));
        }

        // Auto-scale Y axis
        float maxVal = Float.MIN_VALUE, minVal = Float.MAX_VALUE;
        for (Entry e : entries) {
            if (e.getY() > maxVal) maxVal = e.getY();
            if (e.getY() < minVal) minVal = e.getY();
        }
        float margin = (maxVal - minVal) * 0.1f;
        lineChart.getAxisLeft().setAxisMaximum(maxVal + margin);
        lineChart.getAxisLeft().setAxisMinimum(minVal - margin);

        LineDataSet dataSet = new LineDataSet(entries, "EEG Signal (µV)");
        dataSet.setColor(Color.parseColor("#2E5BFF"));
        dataSet.setLineWidth(1.5f);
        dataSet.setDrawCircles(false);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.LINEAR);

        lineChart.setData(new LineData(dataSet));
        lineChart.invalidate();
    }

    private void setupChart() {
        lineChart.getDescription().setEnabled(false);
        lineChart.setTouchEnabled(true);
        lineChart.setDragEnabled(true);
        lineChart.setScaleEnabled(true);
        lineChart.setPinchZoom(true);
        lineChart.setDrawGridBackground(false);
        lineChart.setBackgroundColor(Color.WHITE);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(true);
        xAxis.setGridColor(Color.parseColor("#EEEEEE"));
        xAxis.setTextColor(Color.parseColor("#888888"));

        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.parseColor("#EEEEEE"));
        leftAxis.setTextColor(Color.parseColor("#888888"));
        leftAxis.setAxisMaximum(100f);
        leftAxis.setAxisMinimum(-100f);

        lineChart.getAxisRight().setEnabled(false);
        lineChart.getLegend().setEnabled(false);
    }

    private void loadMockEegData() {
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < 500; i++) {
            float timeMs = i * 4f;
            float noise = (float) (Math.random() * 6 - 3);
            float base = (float) (10 * Math.sin(i * 0.1));
            entries.add(new Entry(timeMs, base + noise));
        }
        LineDataSet dataSet = new LineDataSet(entries, "EEG Signal");
        dataSet.setColor(Color.parseColor("#2E5BFF"));
        dataSet.setLineWidth(2f);
        dataSet.setDrawCircles(false);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setCubicIntensity(0.15f);

        lineChart.setData(new LineData(dataSet));
        lineChart.invalidate();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
