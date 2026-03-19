package com.simats.eegfilterpro;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.android.material.button.MaterialButtonToggleGroup;

import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DigitalSignalViewerActivity extends AppCompatActivity {

    private LineChart digitalChart;
    private MaterialButtonToggleGroup modeToggleGroup;
    private List<Entry> sampleData = new ArrayList<>();
    private int fileId = -1;
    private TextView tvCursorValue;
    private ArrayList<String> selectedChannels = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_digital_viewer);

        fileId = getIntent().getIntExtra("file_id", -1);
        selectedChannels = getIntent().getStringArrayListExtra("selected_channels");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        digitalChart = findViewById(R.id.digital_chart);
        modeToggleGroup = findViewById(R.id.mode_toggle_group);
        tvCursorValue = findViewById(R.id.tv_cursor_value);

        setupChart();

        // Fetch real data from backend
        if (fileId != -1) {
            fetchRealData();
        } else {
            generateDigitalMockData();
            updateDisplayMode(R.id.btn_line_mode);
        }

        modeToggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                updateDisplayMode(checkedId);
            }
        });

        // Step 3: Frequency Spectrum (FFT Analysis)
        findViewById(R.id.btn_analyze_frequency).setOnClickListener(v -> {
            Intent intent = new Intent(DigitalSignalViewerActivity.this, FrequencySpectrumActivity.class);
            intent.putExtra("file_id", fileId);
            if (selectedChannels != null && !selectedChannels.isEmpty()) {
                intent.putExtra("channel", selectedChannels.get(0));
            }
            startActivity(intent);
        });
    }

    private void fetchRealData() {
        ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("Loading digital waveform...");
        pd.show();

        String channel = (selectedChannels != null && !selectedChannels.isEmpty()) 
                         ? selectedChannels.get(0) : null;

        RetrofitClient.getInstance().getApiService()
                .getRawPreview(fileId, channel)
                .enqueue(new Callback<ApiModels.RawPreviewResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.RawPreviewResponse> call,
                                           Response<ApiModels.RawPreviewResponse> response) {
                        pd.dismiss();
                        if (response.isSuccessful() && response.body() != null
                                && response.body().data != null) {
                            sampleData.clear();
                            List<Double> data = response.body().data;
                            for (int i = 0; i < data.size(); i++) {
                                // Scale to µV
                                float val = (float) (data.get(i) * 1e6);
                                sampleData.add(new Entry(i, val));
                            }
                            updateDisplayMode(R.id.btn_line_mode);
                        } else {
                            generateDigitalMockData();
                            updateDisplayMode(R.id.btn_line_mode);
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.RawPreviewResponse> call, Throwable t) {
                        pd.dismiss();
                        generateDigitalMockData();
                        updateDisplayMode(R.id.btn_line_mode);
                    }
                });
    }

    private void setupChart() {
        digitalChart.getDescription().setEnabled(false);
        digitalChart.setTouchEnabled(true);
        digitalChart.setDragEnabled(true);
        digitalChart.setScaleEnabled(true);
        digitalChart.setPinchZoom(true);
        digitalChart.setDrawGridBackground(false);
        digitalChart.setBackgroundColor(Color.WHITE);

        XAxis xAxis = digitalChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(true);
        xAxis.setGridColor(Color.parseColor("#EEEEEE"));

        digitalChart.getAxisLeft().setDrawGridLines(true);
        digitalChart.getAxisLeft().setGridColor(Color.parseColor("#EEEEEE"));
        digitalChart.getAxisRight().setEnabled(false);

        // Cursor Selection Listener
        digitalChart.setOnChartValueSelectedListener(new com.github.mikephil.charting.listener.OnChartValueSelectedListener() {
            @Override
            public void onValueSelected(Entry e, com.github.mikephil.charting.highlight.Highlight h) {
                tvCursorValue.setText(String.format("%.2f µV (Sample: %d)", e.getY(), (int)e.getX()));
            }

            @Override
            public void onNothingSelected() {
                tvCursorValue.setText("Select point");
            }
        });
    }

    private void generateDigitalMockData() {
        sampleData.clear();
        for (int i = 0; i < 512; i++) {
            float val = (float) (Math.sin(i * 0.1) * 30 + Math.random() * 5);
            sampleData.add(new Entry(i, (float) Math.round(val)));
        }
    }

    private void updateDisplayMode(int checkedId) {
        String label = (selectedChannels != null && !selectedChannels.isEmpty()) 
                       ? "Channel: " + selectedChannels.get(0) : "EEG Signal";
        LineDataSet dataSet = new LineDataSet(sampleData, label);
        dataSet.setColor(Color.parseColor("#2563EB"));
        dataSet.setCircleColor(Color.parseColor("#2563EB"));
        dataSet.setDrawValues(false);

        if (checkedId == R.id.btn_line_mode) {
            dataSet.setMode(LineDataSet.Mode.LINEAR);
            dataSet.setDrawCircles(false);
            dataSet.setLineWidth(2f);
        } else if (checkedId == R.id.btn_step_mode) {
            dataSet.setMode(LineDataSet.Mode.STEPPED);
            dataSet.setDrawCircles(true);
            dataSet.setCircleRadius(2f);
            dataSet.setLineWidth(1.5f);
        } else if (checkedId == R.id.btn_point_mode) {
            dataSet.setMode(LineDataSet.Mode.LINEAR);
            dataSet.setDrawCircles(true);
            dataSet.setCircleRadius(3f);
            dataSet.setLineWidth(0f);
        }

        LineData lineData = new LineData(dataSet);
        digitalChart.setData(lineData);

        // Auto-scale
        if (!sampleData.isEmpty()) {
            float maxV = -Float.MAX_VALUE, minV = Float.MAX_VALUE;
            for (Entry e : sampleData) {
                if (e.getY() > maxV) maxV = e.getY();
                if (e.getY() < minV) minV = e.getY();
            }
            float margin = (maxV - minV) * 0.15f;
            digitalChart.getAxisLeft().setAxisMaximum(maxV + margin);
            digitalChart.getAxisLeft().setAxisMinimum(minV - margin);
        }

        digitalChart.invalidate();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
