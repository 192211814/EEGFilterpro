package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HelpSupportActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help_support);

        Toolbar toolbar = findViewById(R.id.toolbarHelpSupport);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation_help);
        bottomNavigationView.setSelectedItemId(R.id.nav_home);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                startActivity(new Intent(HelpSupportActivity.this, DashboardActivity.class));
                return true;
            }
            return false;
        });

        // Detailed EEG Guide
        TextView detailedEegGuide = findViewById(R.id.detailed_eeg_guide_text);
        detailedEegGuide.setOnClickListener(v -> {
            StringBuilder content = new StringBuilder();
            content.append("1. Introduction to EEG\n");
            content.append("Electroencephalography (EEG) is a non-invasive method to record electrical activity of the brain. It measures voltage fluctuations resulting from ionic current within the neurons of the brain.\n\n");
            
            content.append("2. Why Filtering is Needed\n");
            content.append("EEG signals are very low in amplitude (microvolts) and are easily contaminated by noise such as power line interference (50/60 Hz), muscle movements (EMG), and eye blinks (EOG). Filtering is essential to extract clean brainwave data for analysis.\n\n");
            
            content.append("3. Types of Filters\n");
            content.append("• High Pass: Removes low-frequency drifts and DC offsets.\n");
            content.append("• Low Pass: Removes high-frequency noise and prevents aliasing.\n");
            content.append("• Bandpass: Allows a specific range of frequencies (e.g., 0.5 - 50 Hz).\n");
            content.append("• Notch Filter: Specifically removes a single frequency, usually 50Hz or 60Hz power line noise.\n\n");
            
            content.append("4. FFT (Fast Fourier Transform)\n");
            content.append("FFT is an algorithm that computes the discrete Fourier transform of a sequence. It converts the EEG signal from the time domain to the frequency domain, allowing us to see which brainwave frequencies are dominant.\n\n");
            
            content.append("5. Brainwave Bands\n");
            content.append("• Delta (0.5 - 4 Hz): Deep sleep, restorative power.\n");
            content.append("• Theta (4 - 8 Hz): Drowsiness, meditation, light sleep.\n");
            content.append("• Alpha (8 - 13 Hz): Relaxed alertness, eyes closed.\n");
            content.append("• Beta (13 - 30 Hz): Active thinking, focus, high alertness.\n\n");
            
            content.append("6. Project Objective\n");
            content.append("The primary goal of this project is to provide a robust tool for real-time and offline EEG signal processing, specializing in effective noise removal while preserving the integrity of neural information for research and clinical assessment.");

            Intent intent = new Intent(HelpSupportActivity.this, GuideDetailActivity.class);
            intent.putExtra(GuideDetailActivity.EXTRA_TITLE, "Detailed EEG Guide");
            intent.putExtra(GuideDetailActivity.EXTRA_CONTENT, content.toString());
            startActivity(intent);
        });

        TextView gettingStarted = findViewById(R.id.getting_started_text);
        gettingStarted.setOnClickListener(v -> {
            Intent intent = new Intent(HelpSupportActivity.this, GuideDetailActivity.class);
            intent.putExtra(GuideDetailActivity.EXTRA_TITLE, "Getting Started");
            intent.putExtra(GuideDetailActivity.EXTRA_CONTENT, "This application is designed to perform digital filtering of EEG signals to remove power line interference (50/60 Hz noise). \nTo begin, navigate to the Projects section and create a new analysis session. \nUpload the EEG dataset in the supported format and verify the signal preview. \nOnce the data is loaded successfully, proceed to filter configuration to select appropriate parameters for noise removal.");
            startActivity(intent);
        });

        TextView importingData = findViewById(R.id.importing_data_text);
        importingData.setOnClickListener(v -> {
            Intent intent = new Intent(HelpSupportActivity.this, GuideDetailActivity.class);
            intent.putExtra(GuideDetailActivity.EXTRA_TITLE, "Importing Data");
            intent.putExtra(GuideDetailActivity.EXTRA_CONTENT, "The Import Data section allows users to load raw EEG recordings into the application. \nSupported file formats include standard biomedical signal formats such as CSV or TXT. \nAfter selecting a file, the system validates the sampling frequency and signal structure. \nA preview of the raw EEG waveform is displayed to confirm successful loading.");
            startActivity(intent);
        });

        TextView filterConfiguration = findViewById(R.id.filter_configuration_text);
        filterConfiguration.setOnClickListener(v -> {
            Intent intent = new Intent(HelpSupportActivity.this, GuideDetailActivity.class);
            intent.putExtra(GuideDetailActivity.EXTRA_TITLE, "Filter Configuration");
            intent.putExtra(GuideDetailActivity.EXTRA_CONTENT, "In the Filter Configuration section, users can select the appropriate digital filter type such as FIR or IIR. \nSpecify parameters including cutoff frequency, filter order, and noise frequency (50 Hz or 60 Hz). \nThe application provides guidance to help choose optimal values based on signal characteristics.");
            startActivity(intent);
        });

        TextView interpretingResults = findViewById(R.id.interpreting_results_text);
        interpretingResults.setOnClickListener(v -> {
            Intent intent = new Intent(HelpSupportActivity.this, GuideDetailActivity.class);
            intent.putExtra(GuideDetailActivity.EXTRA_TITLE, "Interpreting Results");
            intent.putExtra(GuideDetailActivity.EXTRA_CONTENT, "The Interpreting Results section presents both raw and filtered EEG signals for comparison. \nUsers can visually analyze the effectiveness of noise removal through waveform visualization. \nReduction in power line interference should be observed without distortion of the underlying brain signal. \nThe application supports clear graphical representation to assist in academic evaluation and research documentation.");
            startActivity(intent);
        });

        android.widget.Button contactSupportButton = findViewById(R.id.contact_support_button);
        contactSupportButton.setOnClickListener(v -> {
            android.widget.Toast.makeText(HelpSupportActivity.this, "Connecting to Support...", android.widget.Toast.LENGTH_SHORT).show();
            // TODO: Implement actual email or call intent
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
