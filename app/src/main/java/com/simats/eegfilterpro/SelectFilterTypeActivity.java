package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class SelectFilterTypeActivity extends AppCompatActivity {

    private int fileId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_filter_type);

        fileId = getIntent().getIntExtra("file_id", -1);

        Toolbar toolbar = findViewById(R.id.toolbarSelectFilter);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        final String[] selectedType = {"notch"}; // Default selection

        com.google.android.material.card.MaterialCardView notchCard = findViewById(R.id.notch_filter_card);
        com.google.android.material.card.MaterialCardView bandpassCard = findViewById(R.id.band_pass_filter_card);
        com.google.android.material.card.MaterialCardView highpassCard = findViewById(R.id.high_pass_filter_card);

        // Initial state
        updateSelectionUI(notchCard, bandpassCard, highpassCard);

        notchCard.setOnClickListener(v -> {
            selectedType[0] = "notch";
            updateSelectionUI(notchCard, bandpassCard, highpassCard);
        });
        
        bandpassCard.setOnClickListener(v -> {
            selectedType[0] = "bandpass";
            updateSelectionUI(bandpassCard, notchCard, highpassCard);
        });
        
        highpassCard.setOnClickListener(v -> {
            selectedType[0] = "highpass";
            updateSelectionUI(highpassCard, notchCard, bandpassCard);
        });

        Button nextButton = findViewById(R.id.next_configuration_button);
        nextButton.setOnClickListener(v -> startConfiguration(selectedType[0]));
    }

    private void updateSelectionUI(com.google.android.material.card.MaterialCardView selected, 
                                   com.google.android.material.card.MaterialCardView... others) {
        selected.setStrokeWidth(4);
        selected.setStrokeColor(android.graphics.Color.parseColor("#2563EB"));
        for (com.google.android.material.card.MaterialCardView other : others) {
            other.setStrokeWidth(0);
        }
    }

    private void startConfiguration(String type) {
        Intent intent;
        if ("notch".equals(type)) {
            intent = new Intent(SelectFilterTypeActivity.this, NotchConfigurationActivity.class);
        } else if ("bandpass".equals(type) || "highpass".equals(type)) {
            intent = new Intent(SelectFilterTypeActivity.this, SelectFilterImplementationActivity.class);
        } else {
            intent = new Intent(SelectFilterTypeActivity.this, SelectFilterImplementationActivity.class);
        }
        intent.putExtra("filter_type", type);
        intent.putExtra("file_id", fileId);
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
