package com.simats.eegfilterpro;

import com.google.android.material.button.MaterialButtonToggleGroup;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;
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

public class IirParametersActivity extends AppCompatActivity {

    private int fileId = -1;
    private MaterialButtonToggleGroup topologyToggle;
    private LinearLayout chebyshevContainer;
    private com.google.android.material.slider.Slider orderSlider, cutoffSlider, rippleSlider, attenSlider;
    private TextView orderText, cutoffText, rippleText, attenText;
    private LineChart magnitudeChart;
    
    private final Handler debounceHandler = new Handler(Looper.getMainLooper());
    private Runnable previewRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_iir_parameters);

        fileId = getIntent().getIntExtra("file_id", -1);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        topologyToggle = findViewById(R.id.toggle_group_filter_type);
        chebyshevContainer = findViewById(R.id.chebyshev_params_container);
        
        orderSlider = findViewById(R.id.slider_order);
        cutoffSlider = findViewById(R.id.slider_cutoff);
        rippleSlider = findViewById(R.id.slider_ripple);
        attenSlider = findViewById(R.id.slider_atten);
        
        orderText = findViewById(R.id.order_value);
        cutoffText = findViewById(R.id.cutoff_value);
        rippleText = findViewById(R.id.ripple_value);
        attenText = findViewById(R.id.atten_value);
        
        magnitudeChart = findViewById(R.id.magnitude_chart_preview);

        // Topology Toggle Listener
        topologyToggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.button_chebyshev) {
                    chebyshevContainer.setVisibility(View.VISIBLE);
                } else {
                    chebyshevContainer.setVisibility(View.GONE);
                }
                updatePreviewDebounced();
            }
        });

        // Initialize Sliders
        orderSlider.addOnChangeListener((slider, value, fromUser) -> {
            orderText.setText("Order: " + (int)value);
            updatePreviewDebounced();
        });

        cutoffSlider.addOnChangeListener((slider, value, fromUser) -> {
            cutoffText.setText(String.format("%.1f Hz", value));
            updatePreviewDebounced();
        });

        rippleSlider.addOnChangeListener((slider, value, fromUser) -> {
            rippleText.setText(String.format("%.1f dB", value));
            updatePreviewDebounced();
        });

        attenSlider.addOnChangeListener((slider, value, fromUser) -> {
            attenText.setText(String.format("%.1f dB", value));
            updatePreviewDebounced();
        });

        findViewById(R.id.apply_config_button).setOnClickListener(v -> {
            // 1. Validate parameters (already clamped by sliders, but we can add logical checks)
            String topology = (topologyToggle.getCheckedButtonId() == R.id.button_chebyshev) ? "chebyshev" : "butterworth";
            int order = (int) orderSlider.getValue();
            double cutoff = (double) cutoffSlider.getValue();

            // 2. Prepare Intent for next screen
            Intent intent = new Intent(IirParametersActivity.this, CutoffFrequencyActivity.class);
            
            // 3. Forward all existing extras (file_id, filter_type, etc.)
            if (getIntent().getExtras() != null) {
                intent.putExtras(getIntent().getExtras());
            }

            // 4. Add current screen's configuration
            intent.putExtra("implementation", "IIR");
            intent.putExtra("topology", topology);
            intent.putExtra("order", order);
            intent.putExtra("l_freq", cutoff); 
            intent.putExtra("passband_ripple", rippleSlider.getValue());
            intent.putExtra("stopband_atten", attenSlider.getValue());

            // 5. Navigate to the next activity
            // IMPORTANT: Do NOT call finish() here if you want to allow the user to come back to this screen
            startActivity(intent);
        });

        // Fetch Metadata to set slider limits
        if (fileId != -1) {
            RetrofitClient.getInstance().getApiService().getMetadata(fileId)
                .enqueue(new Callback<ApiModels.MetadataResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.MetadataResponse> call, Response<ApiModels.MetadataResponse> response) {
                        if (response.isSuccessful() && response.body() != null && !isFinishing()) {
                            float maxFreq = (float) (response.body().samplingRate / 2.0);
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

    private void updatePreviewDebounced() {
        debounceHandler.removeCallbacks(previewRunnable);
        previewRunnable = this::fetchAndDisplayPreview;
        debounceHandler.postDelayed(previewRunnable, 500);
    }

    private void fetchAndDisplayPreview() {
        String topology = (topologyToggle.getCheckedButtonId() == R.id.button_chebyshev) ? "chebyshev" : "butterworth";
        String filterType = getIntent().getStringExtra("filter_type");
        if (filterType == null) filterType = "lowpass";

        float cutoff = cutoffSlider.getValue();
        int order = (int) orderSlider.getValue();
        float ripple = rippleSlider.getValue();
        int fileId = getIntent().getIntExtra("file_id", -1);

        // Map cutoff to lFreq/hFreq based on filter type
        float lFreq = 1.0f, hFreq = 40.0f;
        if ("highpass".equalsIgnoreCase(filterType)) lFreq = cutoff;
        else if ("lowpass".equalsIgnoreCase(filterType)) hFreq = cutoff;
        else { lFreq = cutoff - 2; hFreq = cutoff + 2; } // Bandpass approx

        RetrofitClient.getInstance().getApiService().getFilterPreviewParams(
            fileId, filterType, "IIR", lFreq, hFreq, order,
            null, 0, topology, ripple, 30.0f
        ).enqueue(new Callback<ApiModels.FilterPreviewResponse>() {
            @Override
            public void onResponse(Call<ApiModels.FilterPreviewResponse> call, Response<ApiModels.FilterPreviewResponse> response) {
                if (response.isSuccessful() && response.body() != null && !isFinishing()) {
                    setupChart(magnitudeChart, response.body().freqs, response.body().magnitude, "Magnitude (dB)", android.graphics.Color.parseColor("#10B981"));
                }
            }

            @Override
            public void onFailure(Call<ApiModels.FilterPreviewResponse> call, Throwable t) {
                // Ignore failure for live preview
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
        chart.getXAxis().setEnabled(true); // Enable for frequency labels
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
