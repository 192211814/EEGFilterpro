package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;
import java.util.List;
import java.util.ArrayList;

public class ConfirmationActivity extends AppCompatActivity {

    private String filterType;
    private int fileId;
    private double lFreq;
    private double hFreq;
    private int order;
    private double notchFreq;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirmation);

        // Fix status bar overlap
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.appBarLayoutConfirmation), (v, insets) -> {
            androidx.core.graphics.Insets statusBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.statusBars());
            v.setPadding(0, statusBars.top, 0, 0);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbarConfirmation);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Retrieve all data from Intent
        filterType = getIntent().getStringExtra("filter_type");
        String implementation = getIntent().getStringExtra("implementation");
        fileId = getIntent().getIntExtra("file_id", -1);
        lFreq = getIntent().getDoubleExtra("l_freq", 1.0);
        hFreq = getIntent().getDoubleExtra("h_freq", 40.0);
        order = getIntent().getIntExtra("order", 4);
        notchFreq = getIntent().getDoubleExtra("notch_freq", 50.0);
        
        String window = getIntent().getStringExtra("window_type");
        int taps = getIntent().getIntExtra("taps", 151);
        String topology = getIntent().getStringExtra("topology");
        float ripple = getIntent().getFloatExtra("passband_ripple", 1.0f);
        float atten = getIntent().getFloatExtra("stopband_atten", 40.0f);
        float qFactor = (float) getIntent().getDoubleExtra("q_factor", 30.0);

        // Update UI Summary
        android.widget.TextView typeValue = findViewById(R.id.type_value);
        android.widget.TextView freqValue = findViewById(R.id.target_frequency_value);
        android.widget.TextView orderValue = findViewById(R.id.order_value);
        android.widget.TextView settingsLabel = findViewById(R.id.filter_settings_label);

        String displayType = (implementation != null ? implementation + " " : "") + 
                           (topology != null ? topology : (window != null ? window : "Butterworth"));
        if (typeValue != null) typeValue.setText(displayType);
        if (settingsLabel != null) settingsLabel.setText((filterType != null ? filterType.toUpperCase() : "FILTER") + " SETTINGS");
        
        if (freqValue != null) {
            if ("notch".equalsIgnoreCase(filterType)) {
                freqValue.setText(notchFreq + " Hz");
            } else if ("highpass".equalsIgnoreCase(filterType)) {
                freqValue.setText("> " + lFreq + " Hz");
            } else {
                freqValue.setText(lFreq + " - " + hFreq + " Hz");
            }
        }
        if (orderValue != null) orderValue.setText(order + "th Order");

        Button startProcessingButton = findViewById(R.id.start_processing_button);
        startProcessingButton.setOnClickListener(v -> {
            Intent intent = new Intent(ConfirmationActivity.this, ProcessingActivity.class);
            if (getIntent().getExtras() != null) {
                intent.putExtras(getIntent().getExtras());
            }
            intent.putExtra("order", order); // Ensure latest order
            startActivity(intent);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
