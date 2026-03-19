package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.github.mikephil.charting.charts.LineChart;
import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FirParametersActivity extends AppCompatActivity {

    private com.google.android.material.button.MaterialButtonToggleGroup windowToggle;
    private com.google.android.material.slider.Slider tapsSlider, cutoffSlider;
    private TextView tapsValueText, cutoffValueText;
    private com.github.mikephil.charting.charts.LineChart magnitudeChart;
    private int fileId = -1;
    
    private final Handler debounceHandler = new Handler(Looper.getMainLooper());
    private Runnable previewRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fir_parameters);

        fileId = getIntent().getIntExtra("file_id", -1);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        windowToggle = findViewById(R.id.toggle_group_window_method);
        tapsSlider = findViewById(R.id.slider_taps);
        tapsValueText = findViewById(R.id.filter_length_value);
        magnitudeChart = findViewById(R.id.magnitude_chart_preview);
        
        cutoffSlider = findViewById(R.id.slider_cutoff);
        cutoffValueText = findViewById(R.id.cutoff_value_text);

        // Initial value from order if present
        int initialOrder = getIntent().getIntExtra("order", 4);
        tapsSlider.setValue(Math.min(501, Math.max(51, initialOrder * 50 + 1)));
        tapsValueText.setText((int)tapsSlider.getValue() + " Taps");

        // Slider Listeners
        tapsSlider.addOnChangeListener((slider, value, fromUser) -> {
            tapsValueText.setText((int)value + " Taps");
            updatePreviewDebounced();
        });

        cutoffSlider.addOnChangeListener((slider, value, fromUser) -> {
            cutoffValueText.setText(String.format("%.1f Hz", value));
            updatePreviewDebounced();
        });

        // Toggle Listener
        windowToggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                updatePreviewDebounced();
            }
        });

        com.google.android.material.button.MaterialButton applyBtn = findViewById(R.id.apply_config_button);
        applyBtn.setOnClickListener(v -> {
            try {
                // 1. Validate and get parameters
                String window = getSelectedWindow();
                int taps = (int) tapsSlider.getValue();
                float cutoffValue = cutoffSlider.getValue();

                // 2. Prepare Intent to move forward to CutoffSelection
                Intent intent = new Intent(this, CutoffFrequencyActivity.class);
                
                // 3. Clear and Forward all existing extras (file_id, filter_type)
                Bundle extras = getIntent().getExtras();
                if (extras != null) {
                    intent.putExtras(extras);
                }

                // 4. Force specific values for this step, overriding any defaults
                intent.putExtra("implementation", "FIR");
                intent.putExtra("window_type", window);
                intent.putExtra("taps", taps);
                intent.putExtra("l_freq", (double) cutoffValue);
                
                // 5. Navigate
                startActivity(intent);
                
            } catch (Exception e) {
                Toast.makeText(this, "Navigation error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        });

        // Fetch Metadata to set slider limits
        if (fileId != -1) {
            RetrofitClient.getInstance().getApiService().getMetadata(fileId)
                .enqueue(new Callback<ApiModels.MetadataResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.MetadataResponse> call, Response<ApiModels.MetadataResponse> response) {
                        if (response.isSuccessful() && response.body() != null && !isFinishing()) {
                            float maxFreq = (float) (response.body().samplingRate / 2.0);
                            // Safety: set value within default range first, then expand range
                            cutoffSlider.setValue(Math.min(cutoffSlider.getValue(), 1.0f)); 
                            cutoffSlider.setValueTo(maxFreq);
                            cutoffSlider.setValue(Math.min(20.0f, maxFreq - 1));
                            updatePreviewDebounced();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.MetadataResponse> call, Throwable t) {}
                });
        }

        // Initial Preview
        updatePreviewDebounced();
    }

    private String getSelectedWindow() {
        int checkedId = windowToggle.getCheckedButtonId();
        if (checkedId == R.id.button_hanning) return "hanning";
        if (checkedId == R.id.button_blackman) return "blackman";
        return "hamming";
    }

    private void updatePreviewDebounced() {
        debounceHandler.removeCallbacks(previewRunnable);
        previewRunnable = this::fetchAndDisplayPreview;
        debounceHandler.postDelayed(previewRunnable, 500);
    }

    private void fetchAndDisplayPreview() {
        String filterType = getIntent().getStringExtra("filter_type");
        if (filterType == null) filterType = "bandpass";

        String window = getSelectedWindow();
        int taps = (int) tapsSlider.getValue();
        float cutoff = cutoffSlider.getValue();
        int fileId = getIntent().getIntExtra("file_id", -1);

        // Map cutoff to lFreq/hFreq based on filter type
        float lFreq = 1.0f, hFreq = 40.0f;
        if ("highpass".equalsIgnoreCase(filterType)) lFreq = cutoff;
        else if ("lowpass".equalsIgnoreCase(filterType)) hFreq = cutoff;
        else { lFreq = cutoff - 2; hFreq = cutoff + 2; } // Bandpass approx

        RetrofitClient.getInstance().getApiService().getFilterPreviewParams(
            fileId, filterType, "FIR", lFreq, hFreq, 4, // order isn't used for FIR window method but backend expects it
            window, taps, null, 1.0f, 30.0f
        ).enqueue(new Callback<ApiModels.FilterPreviewResponse>() {
            @Override
            public void onResponse(Call<ApiModels.FilterPreviewResponse> call, Response<ApiModels.FilterPreviewResponse> response) {
                if (response.isSuccessful() && response.body() != null && !isFinishing()) {
                    setupChart(magnitudeChart, response.body().freqs, response.body().magnitude, "Magnitude (dB)", android.graphics.Color.parseColor("#2563EB"));
                }
            }

            @Override
            public void onFailure(Call<ApiModels.FilterPreviewResponse> call, Throwable t) {
                // Silent fail for preview
            }
        });
    }

    private void setupChart(LineChart chart, List<Double> x, List<Double> y, String label, int color) {
        if (chart == null || x == null || y == null) return;
        List<com.github.mikephil.charting.data.Entry> entries = new ArrayList<>();
        for (int i = 0; i < x.size(); i++) {
            entries.add(new com.github.mikephil.charting.data.Entry(x.get(i).floatValue(), y.get(i).floatValue()));
        }
        com.github.mikephil.charting.data.LineDataSet dataSet = new com.github.mikephil.charting.data.LineDataSet(entries, label);
        dataSet.setColor(color);
        dataSet.setDrawCircles(false);
        dataSet.setLineWidth(2f);
        dataSet.setDrawValues(false);
        
        chart.setData(new com.github.mikephil.charting.data.LineData(dataSet));
        chart.getDescription().setEnabled(false);
        chart.getXAxis().setEnabled(true);
        chart.getXAxis().setDrawGridLines(true);
        chart.getXAxis().setPosition(com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM);
        chart.getAxisLeft().setDrawGridLines(true);
        chart.getAxisRight().setEnabled(false);
        chart.getLegend().setEnabled(true);
        chart.invalidate();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
