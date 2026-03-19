package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class CutoffFrequencyActivity extends AppCompatActivity {

    private int fileId;
    private String filterType;
    private float lowFreq = 1.0f;
    private float highFreq = 40.0f;
    private boolean isLowSelection = true;

    private com.google.android.material.slider.Slider freqSlider;
    private com.google.android.material.button.MaterialButtonToggleGroup freqToggle;
    private TextView currentFreqLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cutoff_frequency);

        // ── 1. Read intent data ──────────────────────────────────────────────
        fileId     = getIntent().getIntExtra("file_id", -1);
        filterType = getIntent().getStringExtra("filter_type");
        float intentLow  = (float) getIntent().getDoubleExtra("l_freq", 1.0);
        float intentHigh = (float) getIntent().getDoubleExtra("h_freq", 40.0);

        // ── 2. Bind views ────────────────────────────────────────────────────
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        freqToggle      = findViewById(R.id.toggle_group_freq_type);
        freqSlider      = findViewById(R.id.freq_slider);
        currentFreqLabel = findViewById(R.id.current_freq_label);

        // ── 3. Clamp intent values to slider's default range (0.1 – 100.0)
        //       so we NEVER crash before metadata arrives ───────────────────
        float sliderMin = freqSlider.getValueFrom();   // 0.1
        float sliderMax = freqSlider.getValueTo();     // 100.0

        // Clamp rather than letting the slider throw
        lowFreq  = clamp(intentLow,  sliderMin, sliderMax);
        highFreq = clamp(intentHigh, sliderMin, sliderMax);

        // ── 4. Set initial slider value SAFELY ───────────────────────────────
        setSliderSafe(lowFreq);   // show low cutoff by default (isLowSelection = true)
        updateLabel();

        // ── 5. Highpass mode: hide "High Cutoff" toggle button ───────────────
        if ("highpass".equalsIgnoreCase(filterType)) {
            findViewById(R.id.button_high_freq).setVisibility(View.GONE);
            ((TextView) findViewById(R.id.select_target_label)).setText("Set High-Pass Cutoff");
        }

        // ── 6. Check the toggle AFTER listener is added below ────────────────
        //       (we attach listener first so check() triggers it correctly)
        freqToggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                isLowSelection = (checkedId == R.id.button_low_freq);
                float target = isLowSelection ? lowFreq : highFreq;
                setSliderSafe(target);
                updateLabel();
            }
        });

        freqSlider.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                if (isLowSelection) {
                    lowFreq = value;
                } else {
                    highFreq = value;
                }
                updateLabel();
            }
        });

        // Now it's safe to call check() – the listener will set the slider safely
        freqToggle.check(R.id.button_low_freq);

        // ── 7. Fetch real sampling-rate limits from backend ──────────────────
        if (fileId != -1) {
            com.simats.eegfilterpro.api.RetrofitClient.getInstance()
                .getApiService().getMetadata(fileId)
                .enqueue(new retrofit2.Callback<com.simats.eegfilterpro.api.ApiModels.MetadataResponse>() {
                    @Override
                    public void onResponse(
                            retrofit2.Call<com.simats.eegfilterpro.api.ApiModels.MetadataResponse> call,
                            retrofit2.Response<com.simats.eegfilterpro.api.ApiModels.MetadataResponse> response) {
                        if (response.isSuccessful() && response.body() != null && !isFinishing()) {
                            float nyquist = (float) (response.body().samplingRate / 2.0);
                            float newMax  = Math.max(nyquist, freqSlider.getValueFrom() + 1.0f);

                            // Step A: clamp current slider value before expanding range
                            float safeCurrentVal = clamp(freqSlider.getValue(), freqSlider.getValueFrom(), newMax);
                            setSliderSafe(safeCurrentVal);

                            // Step B: expand range
                            freqSlider.setValueTo(newMax);

                            // Step C: re-clamp stored freqs to new range
                            lowFreq  = clamp(lowFreq,  freqSlider.getValueFrom(), newMax);
                            highFreq = clamp(highFreq, freqSlider.getValueFrom(), newMax);

                            // Step D: refresh slider for current mode
                            setSliderSafe(isLowSelection ? lowFreq : highFreq);
                            updateLabel();
                        }
                    }

                    @Override
                    public void onFailure(
                            retrofit2.Call<com.simats.eegfilterpro.api.ApiModels.MetadataResponse> call,
                            Throwable t) {
                        // Not fatal – default range (0.1–100 Hz) will be used
                    }
                });
        }

        // ── 8. Next button ───────────────────────────────────────────────────
        findViewById(R.id.confirm_button).setOnClickListener(v -> {
            Intent intent = new Intent(CutoffFrequencyActivity.this, FilterOrderActivity.class);
            if (getIntent().getExtras() != null) {
                intent.putExtras(getIntent().getExtras());
            }
            intent.putExtra("l_freq", (double) lowFreq);
            intent.putExtra("h_freq", (double) highFreq);
            startActivity(intent);
        });
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    /** Clamps a value into [min, max]. */
    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    /** Sets the slider value safely – never throws even if value is out of range. */
    private void setSliderSafe(float value) {
        try {
            float safe = clamp(value, freqSlider.getValueFrom(), freqSlider.getValueTo());
            // Snap to valid step to prevent IllegalStateException
            safe = snapToStep(safe, freqSlider.getValueFrom(), freqSlider.getStepSize());
            // Final clamp after snapping (rounding might push past bounds)
            safe = clamp(safe, freqSlider.getValueFrom(), freqSlider.getValueTo());
            freqSlider.setValue(safe);
        } catch (Exception e) {
            // As a last resort, reset to minimum
            try { freqSlider.setValue(freqSlider.getValueFrom()); } catch (Exception ignored) {}
        }
    }

    /**
     * Snaps a value to the nearest valid step.
     * Material Slider requires: (value - valueFrom) % stepSize == 0
     */
    private float snapToStep(float value, float valueFrom, float stepSize) {
        if (stepSize <= 0) return value;
        float steps = Math.round((value - valueFrom) / stepSize);
        return valueFrom + steps * stepSize;
    }

    private void updateLabel() {
        if (currentFreqLabel == null) return;
        float displayVal = isLowSelection ? lowFreq : highFreq;
        String prefix    = isLowSelection ? "Low Cutoff" : "High Cutoff";
        currentFreqLabel.setText(String.format("%s: %.1f Hz", prefix, displayVal));
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
