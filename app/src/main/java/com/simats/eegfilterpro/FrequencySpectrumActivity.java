package com.simats.eegfilterpro;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;

import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FrequencySpectrumActivity extends AppCompatActivity {

    private int fileId = -1;
    private BarChart barChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_frequency_spectrum);

        fileId = getIntent().getIntExtra("file_id", -1);

        Toolbar toolbar = findViewById(R.id.toolbarFrequency);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        barChart = findViewById(R.id.spectrum_chart);

        // Fetch real FFT data
        if (fileId != -1) {
            fetchFFTData();
        } else {
            setupBarChart(barChart);
        }

        Button exportDataButton = findViewById(R.id.export_fft_data_button);
        exportDataButton.setText("Detect Powerline Interference");
        exportDataButton.setOnClickListener(v -> {
            Intent intent = new Intent(FrequencySpectrumActivity.this, InterferenceDetectionActivity.class);
            intent.putExtra("file_id", fileId);
            startActivity(intent);
        });
    }

    private void fetchFFTData() {
        ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("Computing FFT...");
        pd.show();

        com.simats.eegfilterpro.utils.ProcessingAlertManager.showStartAlert(this, "FFT Analysis");
        com.simats.eegfilterpro.utils.ProcessingAlertManager.showProgressAlert(this, "FFT Analysis", 10);

        // Use first channel for FFT - we need to get channel name first
        RetrofitClient.getInstance().getApiService()
                .getMetadata(fileId)
                .enqueue(new Callback<ApiModels.MetadataResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.MetadataResponse> call,
                                           Response<ApiModels.MetadataResponse> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().channels != null
                                && !response.body().channels.isEmpty()) {
                            String firstChannel = response.body().channels.get(0);
                            fetchFFTForChannel(firstChannel, pd);
                        } else {
                            pd.dismiss();
                            setupBarChart(barChart);
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.MetadataResponse> call, Throwable t) {
                        pd.dismiss();
                        setupBarChart(barChart);
                    }
                });
    }

    private void fetchFFTForChannel(String channel, ProgressDialog pd) {
        RetrofitClient.getInstance().getApiService()
                .getFFT(fileId, channel)
                .enqueue(new Callback<ApiModels.FFTResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.FFTResponse> call,
                                           Response<ApiModels.FFTResponse> response) {
                        pd.dismiss();
                        if (response.isSuccessful() && response.body() != null) {
                            com.simats.eegfilterpro.utils.ProcessingAlertManager.showProgressAlert(FrequencySpectrumActivity.this, "FFT Analysis", 90);
                            displayRealFFT(response.body());
                            com.simats.eegfilterpro.utils.ProcessingAlertManager.showCompletionAlert(FrequencySpectrumActivity.this, "FFT Analysis");
                        } else {
                            com.simats.eegfilterpro.utils.ProcessingAlertManager.showErrorAlert(FrequencySpectrumActivity.this, "FFT Analysis", "API computation failed");
                            Toast.makeText(FrequencySpectrumActivity.this,
                                    "FFT failed, showing sample", Toast.LENGTH_SHORT).show();
                            setupBarChart(barChart);
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.FFTResponse> call, Throwable t) {
                        pd.dismiss();
                        com.simats.eegfilterpro.utils.ProcessingAlertManager.showErrorAlert(FrequencySpectrumActivity.this, "FFT Analysis", t.getMessage());
                        setupBarChart(barChart);
                    }
                });
    }

    private void displayRealFFT(ApiModels.FFTResponse fftData) {
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.setDrawGridBackground(false);
        barChart.setDrawBorders(false);
        barChart.setTouchEnabled(true);
        barChart.setDragEnabled(true);
        barChart.setScaleEnabled(true);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.TOP);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(false);
        xAxis.setTextColor(android.graphics.Color.parseColor("#9E9E9E"));
        xAxis.setTextSize(8f);

        YAxis leftAxis = barChart.getAxisLeft();
        leftAxis.setEnabled(false);
        leftAxis.setAxisMinimum(0f);

        barChart.getAxisRight().setEnabled(false);

        ArrayList<BarEntry> entries = new ArrayList<>();
        int normalColor = android.graphics.Color.parseColor("#34D399"); // Emerald Green
        int noiseColor = android.graphics.Color.parseColor("#EF4444");  // Red for 50/60Hz
        int peakColor = android.graphics.Color.parseColor("#2563EB");   // Blue for signal peak

        List<Double> freqs = fftData.frequencies;
        List<Double> mags = fftData.magnitudes;

        if (freqs == null || mags == null) {
            setupBarChart(barChart);
            return;
        }

        // Find dominant peak
        float maxMag = 0;
        int maxIndex = -1;
        for (int i = 0; i < mags.size(); i++) {
            float m = mags.get(i).floatValue();
            if (m > maxMag) {
                maxMag = m;
                maxIndex = i;
            }
        }

        // Only show up to 128 Hz for readability
        ArrayList<Integer> colors = new ArrayList<>(); // Moved here to be initialized before loop
        for (int i = 0; i < freqs.size() && i < mags.size(); i++) {
            float freq = freqs.get(i).floatValue();
            if (freq > 128) break;

            float mag = mags.get(i).floatValue();
            entries.add(new BarEntry(freq, mag));

            // Color logic
            if ((freq >= 49.5 && freq <= 50.5) || (freq >= 59.5 && freq <= 60.5)) {
                colors.add(noiseColor);
            } else if (i == maxIndex) {
                colors.add(peakColor);
            } else {
                colors.add(normalColor);
            }
        }

        // Re-initialize xAxis and leftAxis to apply new settings
        xAxis = barChart.getXAxis();
        xAxis.setLabelCount(10, false);
        xAxis.setDrawLabels(true);
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(true); // Added for better readability
        xAxis.setDrawAxisLine(true); // Added for better readability
        xAxis.setTextColor(android.graphics.Color.parseColor("#9E9E9E"));
        xAxis.setTextSize(8f);


        leftAxis = barChart.getAxisLeft();
        leftAxis.setEnabled(true);
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(maxMag * 1.2f);
        leftAxis.setDrawGridLines(true);
        leftAxis.setTextColor(android.graphics.Color.parseColor("#9E9E9E")); // Added for consistency
        leftAxis.setTextSize(8f); // Added for consistency


        BarDataSet dataSet = new BarDataSet(entries, "Dominant Peaks Highlighted");
        dataSet.setColors(colors);
        dataSet.setDrawValues(false);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.8f);

        barChart.setData(data);
        barChart.invalidate();

        // Warning Toast if noise detected
        for (int i=0; i < freqs.size(); i++) {
            float f = freqs.get(i).floatValue();
            if (((f >= 49.5 && f <= 50.5) || (f >= 59.5 && f <= 60.5)) && mags.get(i) > maxMag * 0.3) {
                Toast.makeText(this, "⚠ Powerline Interference Detected!", Toast.LENGTH_LONG).show();
                break;
            }
        }
    }

    private void setupBarChart(BarChart chart) {
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setDrawGridBackground(false);
        chart.setDrawBorders(false);
        chart.setTouchEnabled(false);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.TOP);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(false);
        xAxis.setTextColor(android.graphics.Color.parseColor("#9E9E9E"));
        xAxis.setTextSize(8f);
        xAxis.setLabelCount(5, true);
        xAxis.setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                if (value == 0) return "0 Hz";
                if (value == 25) return "25 Hz";
                if (value == 50) return "50 Hz";
                if (value == 75) return "75 Hz";
                if (value == 100) return "100 Hz";
                return "";
            }
        });

        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setEnabled(false);
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(100f);
        chart.getAxisRight().setEnabled(false);

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<Integer> colors = new ArrayList<>();
        int normalColor = android.graphics.Color.parseColor("#64B5F6");
        int peakColor = android.graphics.Color.parseColor("#EF5350");

        for (int i = 0; i <= 100; i += 4) {
            float val = 80f;
            entries.add(new BarEntry(i, val));
            if (i == 50 || i == 52) colors.add(peakColor);
            else colors.add(normalColor);
        }

        BarDataSet dataSet = new BarDataSet(entries, "FFT Data");
        dataSet.setColors(colors);
        dataSet.setDrawValues(false);

        BarData data = new BarData(dataSet);
        data.setBarWidth(3f);
        chart.setData(data);
        chart.invalidate();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
