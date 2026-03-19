package com.simats.eegfilterpro;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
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

public class SignalComparisonActivity extends AppCompatActivity {

    private LineChart beforeChart, afterChart;
    private TextView beforeLabel, afterLabel;
    private Button toggleButton;
    private Button overlayButton;
    private boolean isFftView = false;
    private boolean isOverlay = false;
    private int fileId = -1;

    // Store real data for toggling
    private List<Entry> realRawEntries = null;
    private List<Entry> realFilteredEntries = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signal_comparison);

        fileId = getIntent().getIntExtra("file_id", -1);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        beforeChart = findViewById(R.id.before_chart);
        afterChart  = findViewById(R.id.after_chart);
        beforeLabel = findViewById(R.id.before_label);
        afterLabel  = findViewById(R.id.after_label);
        toggleButton = findViewById(R.id.toggle_fft_button);
        overlayButton = new Button(this); // Dynamically adding for now or check layout
        
        setupCharts();

        // Fetch real comparison data
        if (fileId != -1) {
            fetchCompareData();
        } else {
            showTimeDomain();
        }

        toggleButton.setOnClickListener(v -> {
            isFftView = !isFftView;
            if (isFftView) {
                showFrequencyDomain();
                toggleButton.setText("Switch to Time Domain");
            } else {
                showTimeDomain();
                toggleButton.setText("Switch to Frequency Spectrum");
            }
        });

        // Step 12: Overlay mode
        findViewById(R.id.btn_overlay_mode).setOnClickListener(v -> {
            isOverlay = !isOverlay;
            applyVisualMode();
        });

        // Step 12: Difference signal view
        findViewById(R.id.btn_diff_view).setOnClickListener(v -> {
            showDifferenceSignal();
        });

        Button saveReportButton = findViewById(R.id.save_report_button);
        saveReportButton.setOnClickListener(v -> {
            Intent intent = new Intent(SignalComparisonActivity.this, SignalAnalysisActivity.class);
            intent.putExtra("file_id", fileId);
            startActivity(intent);
        });
    }

    private void applyVisualMode() {
        if (isOverlay) {
            afterChart.setVisibility(android.view.View.GONE);
            afterLabel.setVisibility(android.view.View.GONE);
            beforeLabel.setText("Overlay: Raw (Red) vs Filtered (Green)");
            
            LineData combinedData = new LineData();
            combinedData.addDataSet(createSet(realRawEntries, "Raw", Color.RED));
            combinedData.addDataSet(createSet(realFilteredEntries, "Filtered", Color.GREEN));
            beforeChart.setData(combinedData);
            beforeChart.invalidate();
        } else {
            afterChart.setVisibility(android.view.View.VISIBLE);
            afterLabel.setVisibility(android.view.View.VISIBLE);
            showTimeDomain();
        }
    }

    private LineDataSet createSet(List<Entry> entries, String label, int color) {
        LineDataSet set = new LineDataSet(entries, label);
        set.setColor(color);
        set.setDrawCircles(false);
        set.setLineWidth(1.2f);
        set.setDrawValues(false);
        return set;
    }

    private void showDifferenceSignal() {
        if (realRawEntries == null || realFilteredEntries == null) return;
        List<Entry> diffEntries = new ArrayList<>();
        int count = Math.min(realRawEntries.size(), realFilteredEntries.size());
        for (int i = 0; i < count; i++) {
            float diff = realRawEntries.get(i).getY() - realFilteredEntries.get(i).getY();
            diffEntries.add(new Entry(realRawEntries.get(i).getX(), diff));
        }
        afterLabel.setText("Difference Signal (Noise/Artifacts Removed)");
        setData(afterChart, diffEntries, "Residual Noise (µV)", Color.GRAY);
    }

    private void fetchCompareData() {
        ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("Loading comparison data...");
        pd.show();

        RetrofitClient.getInstance().getApiService()
                .compareSignals(fileId)
                .enqueue(new Callback<ApiModels.CompareResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.CompareResponse> call,
                                           Response<ApiModels.CompareResponse> response) {
                        pd.dismiss();
                        if (response.isSuccessful() && response.body() != null) {
                            displayRealComparison(response.body());
                        } else {
                            Toast.makeText(SignalComparisonActivity.this,
                                    "Failed to load comparison, showing sample", Toast.LENGTH_SHORT).show();
                            showTimeDomain();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.CompareResponse> call, Throwable t) {
                        pd.dismiss();
                        Toast.makeText(SignalComparisonActivity.this,
                                "Network error, showing sample data", Toast.LENGTH_SHORT).show();
                        showTimeDomain();
                    }
                });
    }

    private void displayRealComparison(ApiModels.CompareResponse data) {
        List<Double> times = data.times;
        List<Double> rawData = data.rawData;
        List<Double> filteredData = data.filteredData;

        if (times == null || rawData == null || filteredData == null) {
            showTimeDomain();
            return;
        }

        realRawEntries = new ArrayList<>();
        realFilteredEntries = new ArrayList<>();

        for (int i = 0; i < Math.min(times.size(), rawData.size()); i++) {
            float timeMs = (float) (times.get(i) * 1000.0);
            float rawUv = (float) (rawData.get(i) * 1e6);
            realRawEntries.add(new Entry(timeMs, rawUv));
        }

        for (int i = 0; i < Math.min(times.size(), filteredData.size()); i++) {
            float timeMs = (float) (times.get(i) * 1000.0);
            float filtUv = (float) (filteredData.get(i) * 1e6);
            realFilteredEntries.add(new Entry(timeMs, filtUv));
        }

        beforeLabel.setText("Before Filter (Raw EEG)");
        afterLabel.setText("After Filter (Filtered EEG)");

        // Auto-scale both charts
        autoScaleChart(beforeChart, realRawEntries);
        autoScaleChart(afterChart, realFilteredEntries);

        setData(beforeChart, realRawEntries, "Raw Signal (µV)", Color.parseColor("#FF5D5D"));
        setData(afterChart, realFilteredEntries, "Filtered Signal (µV)", Color.parseColor("#36D374"));
    }

    private void autoScaleChart(LineChart chart, List<Entry> entries) {
        if (entries == null || entries.isEmpty()) return;
        float maxV = Float.MIN_VALUE, minV = Float.MAX_VALUE;
        for (Entry e : entries) {
            if (e.getY() > maxV) maxV = e.getY();
            if (e.getY() < minV) minV = e.getY();
        }
        float margin = (maxV - minV) * 0.1f;
        chart.getAxisLeft().setAxisMaximum(maxV + margin);
        chart.getAxisLeft().setAxisMinimum(minV - margin);
    }

    private void setupCharts() {
        configureChart(beforeChart);
        configureChart(afterChart);
    }

    private void configureChart(LineChart chart) {
        chart.getDescription().setEnabled(false);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(true);
        chart.setScaleEnabled(true);
        chart.setPinchZoom(true);
        chart.setDrawGridBackground(false);
        chart.setBackgroundColor(Color.WHITE);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(true);
        xAxis.setGridColor(Color.parseColor("#EEEEEE"));
        xAxis.setTextColor(Color.parseColor("#888888"));

        chart.getAxisLeft().setDrawGridLines(true);
        chart.getAxisLeft().setGridColor(Color.parseColor("#EEEEEE"));
        chart.getAxisLeft().setTextColor(Color.parseColor("#888888"));
        chart.getAxisLeft().setAxisMaximum(100f);
        chart.getAxisLeft().setAxisMinimum(-100f);

        chart.getAxisRight().setEnabled(false);
        chart.getLegend().setEnabled(true);
    }

    private void showTimeDomain() {
        beforeLabel.setText("Before Filter (Raw EEG)");
        afterLabel.setText("After Filter (Filtered EEG)");

        if (realRawEntries != null && !realRawEntries.isEmpty()) {
            autoScaleChart(beforeChart, realRawEntries);
            autoScaleChart(afterChart, realFilteredEntries);
            setData(beforeChart, realRawEntries, "Raw Signal (µV)", Color.parseColor("#FF5D5D"));
            setData(afterChart, realFilteredEntries, "Filtered Signal (µV)", Color.parseColor("#36D374"));
        } else {
            setData(beforeChart, generateMockData(false, false), "Raw Signal (µV)", Color.parseColor("#FF5D5D"));
            setData(afterChart, generateMockData(true, false), "Filtered Signal (µV)", Color.parseColor("#36D374"));
        }
    }

    private void showFrequencyDomain() {
        beforeLabel.setText("Frequency Spectrum (Raw)");
        afterLabel.setText("Frequency Spectrum (Filtered)");
        setData(beforeChart, generateMockData(false, true), "Magnitude", Color.parseColor("#FF5D5D"));
        setData(afterChart, generateMockData(true, true), "Magnitude", Color.parseColor("#36D374"));
    }

    private void setData(LineChart chart, List<Entry> entries, String label, int color) {
        LineDataSet dataSet = new LineDataSet(entries, label);
        dataSet.setColor(color);
        dataSet.setDrawCircles(false);
        dataSet.setLineWidth(1.5f);
        dataSet.setMode(LineDataSet.Mode.LINEAR);
        dataSet.setDrawValues(false);

        chart.setData(new LineData(dataSet));
        chart.invalidate();
    }

    private List<Entry> generateMockData(boolean filtered, boolean isFft) {
        List<Entry> entries = new ArrayList<>();
        int count = isFft ? 60 : 200;
        for (int i = 0; i < count; i++) {
            float val;
            if (isFft) {
                val = (float) (Math.exp(-Math.pow(i - 10, 2) / 20) * 50 + Math.random() * (filtered ? 2 : 10));
                if (i > 30) val *= 0.1;
            } else {
                float noise = (float) (Math.random() * (filtered ? 5 : 25));
                val = (float) (Math.sin(i * 0.2) * 40 + noise);
            }
            entries.add(new Entry(i * (isFft ? 1 : 5), val));
        }
        return entries;
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
