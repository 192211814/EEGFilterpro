package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MultiChannelViewActivity extends AppCompatActivity {

    private LineChart chart;
    private ProgressBar progressBar;
    private int fileId;
    private static final float CHANNEL_SPACING = 150f; // vertical offset between channels (µV)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_multi_channel_view);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        fileId = getIntent().getIntExtra("file_id", -1);
        chart = findViewById(R.id.multi_channel_chart);
        progressBar = findViewById(R.id.loading_progress);

        configureChart();
        fetchAndPlotData();

        Button continueButton = findViewById(R.id.continue_button);
        continueButton.setOnClickListener(v -> {
            Intent intent = new Intent(MultiChannelViewActivity.this, SelectChannelsActivity.class);
            intent.putExtra("file_id", fileId);
            startActivity(intent);
        });
    }

    /** Configure chart appearance and interaction */
    private void configureChart() {
        chart.getDescription().setEnabled(false);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(true);
        chart.setScaleEnabled(true);
        chart.setPinchZoom(true);
        chart.setHighlightPerDragEnabled(false);
        chart.setBackgroundColor(android.graphics.Color.WHITE);
        chart.setNoDataText("Loading EEG signals...");

        Legend legend = chart.getLegend();
        legend.setEnabled(true);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);
        legend.setOrientation(Legend.LegendOrientation.VERTICAL);
        legend.setDrawInside(true);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(true);
        xAxis.setGridColor(android.graphics.Color.LTGRAY);
        xAxis.setAxisLineColor(android.graphics.Color.BLACK);

        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(android.graphics.Color.LTGRAY);
        leftAxis.setDrawLabels(false); // Labels hidden as channels are offset
        leftAxis.setAxisLineColor(android.graphics.Color.BLACK);

        chart.getAxisRight().setEnabled(false);
    }

    /** Retrieve multi‑channel data from the backend */
    private void fetchAndPlotData() {
        if (fileId == -1) {
            Toast.makeText(this, "Invalid File ID", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        RetrofitClient.getInstance().getApiService()
                .getMultiChannel(fileId)
                .enqueue(new Callback<ApiModels.MultiChannelResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.MultiChannelResponse> call, Response<ApiModels.MultiChannelResponse> response) {
                        progressBar.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null) {
                            plotChannels(response.body());
                        } else {
                            Toast.makeText(MultiChannelViewActivity.this, "Failed to load data", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.MultiChannelResponse> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(MultiChannelViewActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /** Plot each channel as its own LineDataSet with vertical offset */
    private void plotChannels(ApiModels.MultiChannelResponse data) {
        Map<String, List<Double>> channelsMap = data.channels;
        List<Double> times = data.times;
        if (channelsMap == null || channelsMap.isEmpty() || times == null) {
            chart.setNoDataText("No EEG data available.");
            chart.invalidate();
            return;
        }

        List<ILineDataSet> dataSets = new ArrayList<>();
        int chIndex = 0;
        // Sorting keys might be better for consistent display, but using entrySet here
        for (Map.Entry<String, List<Double>> entry : channelsMap.entrySet()) {
            String channelName = entry.getKey();
            List<Double> channelValues = entry.getValue();
            List<Entry> entries = new ArrayList<>();

            int len = Math.min(times.size(), channelValues.size());
            for (int i = 0; i < len; i++) {
                float x = times.get(i).floatValue();
                // Apply vertical offset for multi-channel visualization
                float y = channelValues.get(i).floatValue() + (chIndex * CHANNEL_SPACING);
                entries.add(new Entry(x, y));
            }

            LineDataSet set = new LineDataSet(entries, channelName);
            int color = getChannelColor(chIndex);
            set.setColor(color);
            set.setDrawCircles(false);
            set.setLineWidth(1.2f);
            set.setDrawValues(false);
            set.setMode(LineDataSet.Mode.LINEAR);
            dataSets.add(set);
            chIndex++;
        }

        LineData lineData = new LineData(dataSets);
        chart.setData(lineData);
        
        // Initial view configuration
        chart.setVisibleXRangeMaximum(10f); // Show 10 seconds initially
        chart.moveViewToX(0f);
        chart.invalidate();
    }

    private int getChannelColor(int index) {
        int[] colors = {
            android.graphics.Color.BLUE, android.graphics.Color.RED, 
            android.graphics.Color.GREEN, android.graphics.Color.MAGENTA,
            android.graphics.Color.DKGRAY, android.graphics.Color.CYAN,
            android.graphics.Color.BLACK, android.graphics.Color.rgb(255, 165, 0) // Orange
        };
        return colors[index % colors.length];
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
