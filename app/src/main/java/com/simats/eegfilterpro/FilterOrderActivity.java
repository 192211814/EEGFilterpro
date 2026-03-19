package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class FilterOrderActivity extends AppCompatActivity {

    private TextView filterOrderNumber;
    private TextView filterOrderSuffix;
    private SeekBar filterOrderSlider;

    private int fileId;
    private String filterType;
    private double notchFreq;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter_order);

        fileId = getIntent().getIntExtra("file_id", -1);
        filterType = getIntent().getStringExtra("filter_type");
        notchFreq = getIntent().getDoubleExtra("notch_freq", 50.0);

        // Fix status bar overlap
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.appBarLayout), (v, insets) -> {
            androidx.core.graphics.Insets statusBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.statusBars());
            v.setPadding(0, statusBars.top, 0, 0);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        filterOrderNumber = findViewById(R.id.filter_order_number);
        filterOrderSuffix = findViewById(R.id.filter_order_suffix);
        filterOrderSlider = findViewById(R.id.filter_order_slider);

        filterOrderSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateFilterOrder(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        findViewById(R.id.decrease_button).setOnClickListener(v -> {
            int progress = filterOrderSlider.getProgress();
            if (progress > 1) {
                filterOrderSlider.setProgress(progress - 1);
            }
        });

        findViewById(R.id.increase_button).setOnClickListener(v -> {
            int progress = filterOrderSlider.getProgress();
            if (progress < filterOrderSlider.getMax()) {
                filterOrderSlider.setProgress(progress + 1);
            }
        });

        // Step 8: Auto Recommendation
        String implementation = getIntent().getStringExtra("implementation");
        Button autoRecommendBtn = findViewById(R.id.auto_recommend_button);
        if (autoRecommendBtn != null) {
            autoRecommendBtn.setOnClickListener(v -> {
                if ("FIR".equalsIgnoreCase(implementation)) {
                    filterOrderSlider.setProgress(120); // Typical high order for FIR
                } else {
                    filterOrderSlider.setProgress(4);   // Typical low order for IIR
                }
            });
        }

        Button finalizeButton = findViewById(R.id.finalize_settings_button);
        finalizeButton.setText("Next: Review Configuration");
        finalizeButton.setOnClickListener(v -> {
            Intent intent = new Intent(FilterOrderActivity.this, ConfirmationActivity.class);
            if (getIntent().getExtras() != null) {
                intent.putExtras(getIntent().getExtras());
            }
            intent.putExtra("order", filterOrderSlider.getProgress());
            startActivity(intent);
        });

        // Initialize with value from previous screen if available, else recommendation
        int passedOrder = getIntent().getIntExtra("order", -1);
        int passedTaps = getIntent().getIntExtra("taps", -1);
        
        if ("FIR".equalsIgnoreCase(implementation)) {
            int initialP = (passedTaps != -1) ? passedTaps : (passedOrder != -1 ? passedOrder * 10 : 100);
            filterOrderSlider.setProgress(Math.min(filterOrderSlider.getMax(), initialP));
        } else {
            int initialP = (passedOrder != -1) ? passedOrder : 4;
            filterOrderSlider.setProgress(Math.min(filterOrderSlider.getMax(), initialP));
        }
        updateFilterOrder(filterOrderSlider.getProgress());
    }

    private void updateFilterOrder(int order) {
        filterOrderNumber.setText(String.valueOf(order));
        switch (order) {
            case 1:
                filterOrderSuffix.setText("st");
                break;
            case 2:
                filterOrderSuffix.setText("nd");
                break;
            case 3:
                filterOrderSuffix.setText("rd");
                break;
            default:
                filterOrderSuffix.setText("th");
                break;
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
