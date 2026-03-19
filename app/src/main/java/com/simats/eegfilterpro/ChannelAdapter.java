package com.simats.eegfilterpro;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.ArrayList;
import java.util.List;

public class ChannelAdapter extends RecyclerView.Adapter<ChannelAdapter.ChannelViewHolder> {

    private List<ChannelData> channelList;
    private int selectedPosition = -1;

    public ChannelAdapter(List<ChannelData> channelList) {
        this.channelList = channelList;
    }

    @NonNull
    @Override
    public ChannelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_channel, parent, false);
        return new ChannelViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChannelViewHolder holder, int position) {
        ChannelData channel = channelList.get(position);
        
        holder.tvLabel.setText(channel.label);
        holder.tvGain.setText(channel.gainUvPerMm + " µV/mm");
        holder.tvMode.setText(channel.filteredMode ? "FILTERED" : "RAW");
        holder.tvMode.setTextColor(channel.filteredMode ? 0xFF10B981 : 0xFF6B7280);
        
        // Filter Indicators
        holder.statusNotch.setVisibility(channel.notchOn ? View.VISIBLE : View.GONE);
        holder.statusBp.setVisibility(channel.bandpassOn ? View.VISIBLE : View.GONE);
        holder.statusHp.setVisibility((channel.highpassOn || channel.lowpassOn) ? View.VISIBLE : View.GONE);

        // Highlight selection
        holder.card.setStrokeWidth(selectedPosition == position ? 4 : 0);
        holder.itemView.setOnClickListener(v -> {
            int old = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(old);
            notifyItemChanged(selectedPosition);
        });

        // Time chips logic
        if (channel.timeScaleSec == 1) holder.chip1s.setChecked(true);
        else if (channel.timeScaleSec == 5) holder.chip5s.setChecked(true);
        
        holder.chipGroupTime.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chip_1s) channel.timeScaleSec = 1;
            else if (checkedId == R.id.chip_5s) channel.timeScaleSec = 5;
            // Update chart scale
            holder.configureChartScale(channel);
        });

        // Charting
        holder.updateChart(channel);
    }

    @Override
    public int getItemCount() {
        return channelList.size();
    }

    static class ChannelViewHolder extends RecyclerView.ViewHolder {
        TextView tvLabel, tvGain, tvMode;
        View statusNotch, statusBp, statusHp;
        LineChart chart;
        MaterialCardView card;
        ChipGroup chipGroupTime;
        Chip chip1s, chip5s;

        public ChannelViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLabel = itemView.findViewById(R.id.tvChannelLabel);
            tvGain = itemView.findViewById(R.id.tv_gain_value);
            tvMode = itemView.findViewById(R.id.tv_mode_label);
            statusNotch = itemView.findViewById(R.id.status_notch);
            statusBp = itemView.findViewById(R.id.status_bp);
            statusHp = itemView.findViewById(R.id.status_hp);
            chart = itemView.findViewById(R.id.chartChannel);
            card = itemView.findViewById(R.id.card_channel);
            chipGroupTime = itemView.findViewById(R.id.chip_group_time);
            chip1s = itemView.findViewById(R.id.chip_1s);
            chip5s = itemView.findViewById(R.id.chip_5s);
            
            configureChart();
        }

        private void configureChart() {
            chart.getDescription().setEnabled(false);
            chart.setTouchEnabled(false);
            chart.setDrawGridBackground(true);
            chart.setGridBackgroundColor(0x08FF0000); // Faint red "paper" look
            chart.getLegend().setEnabled(false);
            
            XAxis xAxis = chart.getXAxis();
            xAxis.setDrawLabels(false);
            xAxis.setDrawGridLines(true);
            xAxis.setGridColor(0x30FF0000); // Faint red vertical lines
            xAxis.setGridLineWidth(0.5f);
            
            YAxis left = chart.getAxisLeft();
            left.setDrawLabels(false);
            left.setDrawGridLines(true);
            left.setGridColor(0x30FF0000); // Faint red horizontal lines
            left.setGridLineWidth(0.5f);
            left.setAxisMinimum(-150f);
            left.setAxisMaximum(150f);
            
            chart.getAxisRight().setEnabled(false);
        }

        public void configureChartScale(ChannelData channel) {
            // Adjust X axis or visibility based on timeScaleSec
            chart.getXAxis().setAxisMaximum(channel.timeScaleSec * 256f); // 256 samples per second
            chart.invalidate();
        }

        public void updateChart(ChannelData data) {
            List<Entry> entries = new ArrayList<>();
            for (int i = 0; i < data.samples.size(); i++) {
                entries.add(new Entry(i, data.samples.get(i).floatValue()));
            }
            
            LineDataSet set = new LineDataSet(entries, data.label);
            set.setColor(data.filteredMode ? 0xFF2563EB : 0xFF6B7280);
            set.setDrawCircles(false);
            set.setLineWidth(1.5f);
            set.setDrawValues(false);
            
            chart.setData(new LineData(set));
            chart.invalidate();
        }
    }
}