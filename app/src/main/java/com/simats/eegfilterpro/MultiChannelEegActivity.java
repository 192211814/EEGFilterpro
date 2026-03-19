package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MultiChannelEegActivity extends AppCompatActivity {

    private int fileId = -1;
    private RecyclerView channelRecyclerView;
    private ChannelAdapter channelAdapter;
    private final List<ChannelData> channelList = new ArrayList<>();
    private final Handler refreshHandler = new Handler(Looper.getMainLooper());
    private Runnable refreshRunnable;
    private boolean dataLoaded = false; // stops polling once we have data
    private static final long REFRESH_INTERVAL_MS = 2000; // 0.5 Hz – fetch every 2s

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_multi_channel_eeg);

        fileId = getIntent().getIntExtra("file_id", -1);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Setup RecyclerView
        channelRecyclerView = findViewById(R.id.channel_recycler_view);
        channelRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        initChannels();
        channelAdapter = new ChannelAdapter(channelList);
        channelRecyclerView.setAdapter(channelAdapter);

        // Global Controls
        Spinner spinnerTime = findViewById(R.id.spinner_time_scale);
        Spinner spinnerGain = findViewById(R.id.spinner_gain);
        TextView btnRaw = findViewById(R.id.btn_raw);
        TextView btnFiltered = findViewById(R.id.btn_filtered);
        ToggleButton toggleNotch = findViewById(R.id.toggle_notch);
        ToggleButton toggleBandpass = findViewById(R.id.toggle_bandpass);
        MaterialButton btnNext = findViewById(R.id.btn_next);

        // Time-scale spinner
        spinnerTime.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                try {
                    String numericPart = parent.getItemAtPosition(position).toString().replaceAll("[^0-9]", "");
                    if (!numericPart.isEmpty()) {
                        int seconds = Integer.parseInt(numericPart);
                        for (ChannelData cd : channelList) cd.timeScaleSec = seconds;
                        channelAdapter.notifyDataSetChanged();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        // Gain spinner
        spinnerGain.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                try {
                    String numericPart = parent.getItemAtPosition(position).toString().replaceAll("[^0-9]", "");
                    if (!numericPart.isEmpty()) {
                        int gain = Integer.parseInt(numericPart);
                        for (ChannelData cd : channelList) cd.gainUvPerMm = gain;
                        channelAdapter.notifyDataSetChanged();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        // RAW / FILTERED toggle
        btnRaw.setOnClickListener(v -> {
            btnRaw.setBackgroundResource(R.drawable.bg_flat_card);
            btnRaw.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
            btnFiltered.setBackground(null);
            setAllChannelsFilteredMode(false);
        });

        btnFiltered.setOnClickListener(v -> {
            btnFiltered.setBackgroundResource(R.drawable.bg_flat_card);
            btnFiltered.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
            btnRaw.setBackground(null);
            setAllChannelsFilteredMode(true);
        });

        toggleNotch.setOnCheckedChangeListener((bv, isChecked) -> setAllChannelsNotch(isChecked));
        toggleBandpass.setOnCheckedChangeListener((bv, isChecked) -> setAllChannelsBandpass(isChecked));

        // ── Next button ──────────────────────────────────────────────────────
        btnNext.setOnClickListener(v -> {
            // Stop background polling before leaving
            if (refreshHandler != null && refreshRunnable != null) {
                refreshHandler.removeCallbacks(refreshRunnable);
            }
            Intent intent = new Intent(this, SelectChannelsActivity.class);
            intent.putExtra("file_id", fileId);
            startActivity(intent);
        });

        // Start fetching data
        if (fileId != -1) {
            startRefreshing();
        } else {
            Toast.makeText(this, "No file selected – showing demo channels", Toast.LENGTH_SHORT).show();
        }
    }

    // ── Initialise 10 default channel slots ─────────────────────────────────
    private void initChannels() {
        // These labels match the first 10 of the EDF file (case-insensitive, dots stripped)
        String[] defaultLabels = {"Fp1", "Fp2", "Fc5", "Fc3", "F3", "F4", "C3", "C4", "O1", "O2"};
        for (String label : defaultLabels) {
            ChannelData data = new ChannelData();
            data.label = label;
            channelList.add(data);
        }
    }

    // ── UI helpers ───────────────────────────────────────────────────────────
    private void setAllChannelsFilteredMode(boolean filtered) {
        for (ChannelData ch : channelList) ch.filteredMode = filtered;
        channelAdapter.notifyDataSetChanged();
    }

    private void setAllChannelsNotch(boolean on) {
        for (ChannelData ch : channelList) ch.notchOn = on;
        channelAdapter.notifyDataSetChanged();
    }

    private void setAllChannelsBandpass(boolean on) {
        for (ChannelData ch : channelList) ch.bandpassOn = on;
        channelAdapter.notifyDataSetChanged();
    }

    // ── Data fetching ────────────────────────────────────────────────────────
    private void startRefreshing() {
        refreshRunnable = new Runnable() {
            @Override
            public void run() {
                if (!dataLoaded) {
                    fetchLiveData();
                    refreshHandler.postDelayed(this, REFRESH_INTERVAL_MS);
                }
            }
        };
        refreshHandler.post(refreshRunnable);
    }

    private void fetchLiveData() {
        RetrofitClient.getInstance().getApiService()
                .getMultiChannel(fileId)
                .enqueue(new Callback<ApiModels.MultiChannelResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.MultiChannelResponse> call,
                                           Response<ApiModels.MultiChannelResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Map<String, List<Double>> map = response.body().channels;
                            if (map == null || map.isEmpty()) return;

                            // Build a normalized key map (strip dots, lowercase)
                            java.util.HashMap<String, List<Double>> normalized = new java.util.HashMap<>();
                            for (Map.Entry<String, List<Double>> entry : map.entrySet()) {
                                String normKey = entry.getKey().replace(".", "").trim().toLowerCase();
                                normalized.put(normKey, entry.getValue());
                            }

                            boolean anyMatch = false;
                            for (ChannelData channel : channelList) {
                                String normLabel = channel.label.replace(".", "").trim().toLowerCase();
                                if (normalized.containsKey(normLabel)) {
                                    channel.updateSamples(normalized.get(normLabel));
                                    anyMatch = true;
                                }
                            }

                            if (anyMatch) {
                                dataLoaded = true; // successful fetch – slow down polling
                            }
                            channelAdapter.notifyDataSetChanged();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.MultiChannelResponse> call, Throwable t) {
                        // Silently retry on next poll cycle
                    }
                });
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (refreshHandler != null && refreshRunnable != null) {
            refreshHandler.removeCallbacks(refreshRunnable);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (fileId != -1 && !dataLoaded) {
            startRefreshing();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
