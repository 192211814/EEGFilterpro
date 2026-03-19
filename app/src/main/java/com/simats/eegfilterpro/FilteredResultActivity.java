package com.simats.eegfilterpro;

import android.app.DownloadManager;
import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;
import android.content.Intent;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FilteredResultActivity extends AppCompatActivity {

    private LineChart lineChart;
    private int fileId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filtered_result);

        fileId = getIntent().getIntExtra("file_id", -1);

        // Fix status bar overlap
        View appBarLayout = findViewById(R.id.appBarLayout);
        if (appBarLayout != null) {
            ViewCompat.setOnApplyWindowInsetsListener(appBarLayout, (v, insets) -> {
                Insets statusBars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
                v.setPadding(0, statusBars.top, 0, 0);
                return insets;
            });
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        lineChart = findViewById(R.id.filtered_line_chart);
        setupChart();

        if (fileId != -1) {
            fetchFilteredData();
        } else {
            displayMockFilteredSignal();
        }

        Button downloadButton = findViewById(R.id.download_button);

        downloadButton.setOnClickListener(v -> {
            if (fileId != -1) {
                downloadFilteredFile();
            } else {
                Toast.makeText(this, "No file available to download", Toast.LENGTH_SHORT).show();
            }
        });

        // Navigation bar logic
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation_filtered);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                Intent intent = new Intent(this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_projects) {
                Intent intent = new Intent(this, ProjectsActivity.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_profile) {
                Intent intent = new Intent(this, ProfileActivity.class);
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    private void fetchFilteredData() {
        ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("Loading filtered result...");
        pd.show();

        RetrofitClient.getInstance().getApiService()
                .getFilteredPreview(fileId)
                .enqueue(new Callback<ApiModels.FilterResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.FilterResponse> call, Response<ApiModels.FilterResponse> response) {
                        pd.dismiss();
                        if (response.isSuccessful() && response.body() != null) {
                            displayRealFilteredData(response.body());
                        } else {
                            Toast.makeText(FilteredResultActivity.this, "Error fetching result", Toast.LENGTH_SHORT).show();
                            displayMockFilteredSignal();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.FilterResponse> call, Throwable t) {
                        pd.dismiss();
                        Toast.makeText(FilteredResultActivity.this, "Network error", Toast.LENGTH_SHORT).show();
                        displayMockFilteredSignal();
                    }
                });
    }

    private void displayRealFilteredData(ApiModels.FilterResponse response) {
        if (response.preview == null) {
            displayMockFilteredSignal();
            return;
        }

        List<Entry> entries = new ArrayList<>();
        List<Double> times = response.preview.times;
        List<Double> data = response.preview.data;

        if (times == null || data == null) {
            displayMockFilteredSignal();
            return;
        }

        for (int i = 0; i < Math.min(times.size(), data.size()); i++) {
            float timeMs = (float) (times.get(i) * 1000.0);
            float valueUv = (float) (data.get(i) * 1e6); // Convert V to uV
            entries.add(new Entry(timeMs, valueUv));
        }

        autoScaleChart(entries);
        updateChart(entries, "#4CAF50");
    }

    private void downloadFilteredFile() {
        if (android.os.Build.VERSION.SDK_INT <= android.os.Build.VERSION_CODES.P) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
                return;
            }
        }

        Toast.makeText(this, "Downloading to Downloads folder...", Toast.LENGTH_SHORT).show();
        
        // Construct the URL for download
        String baseUrl = RetrofitClient.BASE_URL;
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        String downloadUrl = baseUrl + "/download?file_id=" + fileId;
        
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(downloadUrl));
        request.setTitle("EEG_Filtered_" + fileId);
        request.setDescription("Exporting processed EEG signal...");
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        
        // Use unique filename to avoid "file already exists" errors
        String fileName = "EEG_Filtered_" + fileId + "_" + System.currentTimeMillis() + ".edf";
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);
        
        DownloadManager manager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        if (manager != null) {
            long downloadId = manager.enqueue(request);
            // Listen for completion
            android.content.IntentFilter filter = new android.content.IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
            registerReceiver(new android.content.BroadcastReceiver() {
                @Override
                public void onReceive(Context context, android.content.Intent intent) {
                    long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
                    if (id == downloadId) {
                        DownloadManager.Query query = new DownloadManager.Query();
                        query.setFilterById(downloadId);
                        android.database.Cursor cursor = manager.query(query);
                        if (cursor.moveToFirst()) {
                            int statusIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS);
                            int status = cursor.getInt(statusIndex);
                            if (status == DownloadManager.STATUS_SUCCESSFUL) {
                                Toast.makeText(context, "Download Complete!", Toast.LENGTH_LONG).show();
                            } else if (status == DownloadManager.STATUS_FAILED) {
                                int reasonIndex = cursor.getColumnIndex(DownloadManager.COLUMN_REASON);
                                int reason = cursor.getInt(reasonIndex);
                                Toast.makeText(context, "Download Failed: " + reason, Toast.LENGTH_LONG).show();
                            }
                        }
                        cursor.close();
                        unregisterReceiver(this);
                    }
                }
            }, filter);
        }
    }

    private void setupChart() {
        lineChart.getDescription().setEnabled(false);
        lineChart.setTouchEnabled(true);
        lineChart.setDragEnabled(true);
        lineChart.setScaleEnabled(true);
        lineChart.setPinchZoom(true);
        lineChart.setDrawGridBackground(false);
        lineChart.setBackgroundColor(Color.WHITE);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(true);
        xAxis.setGridColor(Color.parseColor("#EEEEEE"));
        xAxis.setTextColor(Color.parseColor("#888888"));

        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.parseColor("#EEEEEE"));
        leftAxis.setTextColor(Color.parseColor("#888888"));

        lineChart.getAxisRight().setEnabled(false);
        lineChart.getLegend().setEnabled(false);
    }

    private void autoScaleChart(List<Entry> entries) {
        if (entries.isEmpty()) return;
        float maxVal = Float.MIN_VALUE, minVal = Float.MAX_VALUE;
        for (Entry e : entries) {
            if (e.getY() > maxVal) maxVal = e.getY();
            if (e.getY() < minVal) minVal = e.getY();
        }
        float margin = (maxVal - minVal) * 0.15f;
        lineChart.getAxisLeft().setAxisMaximum(maxVal + margin);
        lineChart.getAxisLeft().setAxisMinimum(minVal - margin);
    }

    private void updateChart(List<Entry> entries, String colorHex) {
        LineDataSet dataSet = new LineDataSet(entries, "Filtered Signal");
        dataSet.setColor(Color.parseColor(colorHex));
        dataSet.setLineWidth(2.5f);
        dataSet.setDrawCircles(false);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);
        lineChart.invalidate();
    }

    private void displayMockFilteredSignal() {
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < 400; i++) {
            float timeMs = i * 4f;
            float value = (float) (25 * Math.sin(i * 0.1) + 10 * Math.sin(i * 0.05));
            entries.add(new Entry(timeMs, value));
        }
        updateChart(entries, "#4CAF50");
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
