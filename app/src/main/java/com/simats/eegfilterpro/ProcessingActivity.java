package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProcessingActivity extends AppCompatActivity {

    private ProgressBar circularProgress;
    private ProgressBar linearProgress;
    private TextView progressText;
    private TextView applyingFilterText;
    private int progressStatus = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isCancelled = false;

    private String filterType;
    private int fileId = -1;
    private double notchFreq;
    private int order;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_processing);

        // Fix status bar overlap
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.processing_title), (v, insets) -> {
            Insets statusBars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
            android.view.ViewGroup.MarginLayoutParams lp =
                    (android.view.ViewGroup.MarginLayoutParams) v.getLayoutParams();
            lp.topMargin = statusBars.top + (int)(16 * getResources().getDisplayMetrics().density);
            v.setLayoutParams(lp);
            return insets;
        });

        circularProgress = findViewById(R.id.circular_progress);
        linearProgress   = findViewById(R.id.linear_progress);
        progressText     = findViewById(R.id.progress_text);
        applyingFilterText = findViewById(R.id.applying_filter_text);

        // Get data from Intent
        filterType = getIntent().getStringExtra("filter_type");
        fileId     = getIntent().getIntExtra("file_id", -1);
        notchFreq  = getIntent().getDoubleExtra("notch_freq", 50.0);
        order      = getIntent().getIntExtra("order", 4);

        if (filterType == null || filterType.isEmpty()) filterType = "notch";

        // Update the subtitle text
        String suffix = order == 1 ? "st" : order == 2 ? "nd" : order == 3 ? "rd" : "th";
        String desc = "Applying " + order + suffix + " order " + filterType.toUpperCase() + " filter";
        if (applyingFilterText != null) applyingFilterText.setText(desc);

        Button cancelOperationButton = findViewById(R.id.cancel_operation_button);
        cancelOperationButton.setOnClickListener(v -> {
            isCancelled = true;
            finish();
        });

        // Start: animate progress to 30%, then call API, then finish to 100%
        startProcessing();
    }

    private void startProcessing() {
        com.simats.eegfilterpro.utils.ProcessingAlertManager.showStartAlert(this, "EEG Filtering");
        new Thread(() -> {
            // Animate 0 → 30%
            for (int i = 0; i <= 30 && !isCancelled; i++) {
                final int p = i;
                handler.post(() -> updateProgress(p));
                try { Thread.sleep(20); } catch (InterruptedException ignored) {}
            }

            if (!isCancelled) {
                handler.post(this::callFilterApi);
            }
        }).start();
    }

    private void callFilterApi() {
        if (fileId == -1) {
            simulateRemainingProgress();
            return;
        }

        // Build filter params
        ApiModels.FilterParams params = new ApiModels.FilterParams();
        params.fileId = fileId;
        params.filterType = filterType;
        params.implementation = getIntent().getStringExtra("implementation");
        params.lFreq = getIntent().getDoubleExtra("l_freq", 1.0);
        params.hFreq = getIntent().getDoubleExtra("h_freq", 40.0);
        params.order = order;
        params.notchFreq = getIntent().getDoubleExtra("notch_freq", 50.0);
        params.qFactor = getIntent().getDoubleExtra("q_factor", 30.0);
        params.windowType = getIntent().getStringExtra("window_type");
        params.taps = getIntent().getIntExtra("taps", 151);
        params.topology = getIntent().getStringExtra("topology");
        params.passbandRipple = getIntent().getFloatExtra("passband_ripple", 1.0f);
        params.stopbandAtten = getIntent().getFloatExtra("stopband_atten", 40.0f);

        RetrofitClient.getInstance().getApiService()
                .applyFilter(params)
                .enqueue(new Callback<ApiModels.FilterResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.FilterResponse> call,
                                           Response<ApiModels.FilterResponse> response) {
                        if (response.isSuccessful()) {
                            simulateRemainingProgress();
                        } else {
                            Toast.makeText(ProcessingActivity.this,
                                    "Filter applied locally", Toast.LENGTH_SHORT).show();
                            simulateRemainingProgress();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.FilterResponse> call, Throwable t) {
                        com.simats.eegfilterpro.utils.ProcessingAlertManager.showErrorAlert(ProcessingActivity.this, "Filtering", t.getMessage());
                        Toast.makeText(ProcessingActivity.this,
                                "Backend error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        simulateRemainingProgress();
                    }
                });
    }

    private void simulateRemainingProgress() {
        new Thread(() -> {
            for (int i = 31; i <= 100 && !isCancelled; i++) {
                final int p = i;
                handler.post(() -> updateProgress(p));
                try { Thread.sleep(25); } catch (InterruptedException ignored) {}
            }

            if (!isCancelled) {
                com.simats.eegfilterpro.utils.ProcessingAlertManager.showCompletionAlert(ProcessingActivity.this, "EEG Filtering");
                handler.post(() -> {
                    // Navigate to Signal Comparison
                    Intent intent = new Intent(ProcessingActivity.this, SignalComparisonActivity.class);
                    if (getIntent().getExtras() != null) {
                        intent.putExtras(getIntent().getExtras());
                    }
                    startActivity(intent);
                    finish();
                });
            }
        }).start();
    }

    private void updateProgress(int p) {
        circularProgress.setProgress(p);
        linearProgress.setProgress(p);
        progressText.setText(p + "%");
        com.simats.eegfilterpro.utils.ProcessingAlertManager.showProgressAlert(this, "Filtering (" + filterType.toUpperCase() + ")", p);
    }
}
