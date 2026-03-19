package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SelectChannelsActivity extends AppCompatActivity {

    private SelectChannelAdapter adapter;
    private Button visualizeButton;
    private TextView selectAllText;
    private TextView channelsAvailableText;
    private int fileId;
    private List<ChannelData> channelList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_channels);

        fileId = getIntent().getIntExtra("file_id", -1);

        Toolbar toolbar = findViewById(R.id.toolbarSelectChannels);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        visualizeButton = findViewById(R.id.visualize_button);
        selectAllText = findViewById(R.id.select_all_text);
        channelsAvailableText = findViewById(R.id.channels_available_text);
        
        RecyclerView channelsRecyclerView = findViewById(R.id.channels_recycler_view);
        channelsRecyclerView.setLayoutManager(new GridLayoutManager(this, 3)); // Grid of 3 for better labels

        adapter = new SelectChannelAdapter(channelList, count -> {
            visualizeButton.setText("Visualize Selected (" + count + ")");
            visualizeButton.setEnabled(count > 0);
        });
        channelsRecyclerView.setAdapter(adapter);

        // Fetch channel names from backend
        if (fileId != -1) {
            fetchChannels();
        } else {
            loadDefaultChannels();
        }

        // "Select All" Toggle
        final boolean[] isAllSelected = {false};
        selectAllText.setOnClickListener(v -> {
            isAllSelected[0] = !isAllSelected[0];
            adapter.selectAll(isAllSelected[0]);
            selectAllText.setText(isAllSelected[0] ? "Deselect All" : "Select All");
        });

        visualizeButton.setOnClickListener(v -> {
            // Collect selected channel labels
            ArrayList<String> selectedLabels = new ArrayList<>();
            for (ChannelData c : channelList) {
                if (c.isSelected) selectedLabels.add(c.label);
            }
            
            // Step 2: Navigate to Time Domain Visualization
            Intent intent = new Intent(SelectChannelsActivity.this, DigitalSignalViewerActivity.class);
            intent.putExtra("file_id", fileId);
            intent.putStringArrayListExtra("selected_channels", selectedLabels);
            startActivity(intent);
        });
    }

    private void fetchChannels() {
        RetrofitClient.getInstance().getApiService()
                .getMetadata(fileId)
                .enqueue(new Callback<ApiModels.MetadataResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.MetadataResponse> call,
                                           Response<ApiModels.MetadataResponse> response) {
                        if (response.isSuccessful() && response.body() != null
                                && response.body().channels != null) {
                            channelList.clear();
                            for (String label : response.body().channels) {
                                ChannelData data = new ChannelData();
                                data.label = label;
                                channelList.add(data);
                            }
                            channelsAvailableText.setText(channelList.size() + " Channels Available");
                            adapter.notifyDataSetChanged();
                        } else {
                            loadDefaultChannels();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.MetadataResponse> call, Throwable t) {
                        loadDefaultChannels();
                    }
                });
    }

    private void loadDefaultChannels() {
        channelList.clear();
        String[] defaults = {"Fp1","Fp2","F7","F3","Fz","F4","F8","T3","C3","Cz",
                "C4","T4","T5","P3","Pz","P4","T6","O1","O2"};
        for (String ch : defaults) {
            ChannelData data = new ChannelData();
            data.label = ch;
            channelList.add(data);
        }
        channelsAvailableText.setText(channelList.size() + " Demo Channels");
        adapter.notifyDataSetChanged();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}