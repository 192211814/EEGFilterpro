package com.simats.eegfilterpro;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChannelQualityAdapter extends RecyclerView.Adapter<ChannelQualityAdapter.ChannelQualityViewHolder> {

    private List<ChannelQuality> channelQualityList;

    public ChannelQualityAdapter(List<ChannelQuality> channelQualityList) {
        this.channelQualityList = channelQualityList;
    }

    @NonNull
    @Override
    public ChannelQualityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_channel_quality, parent, false);
        return new ChannelQualityViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChannelQualityViewHolder holder, int position) {
        ChannelQuality channelQuality = channelQualityList.get(position);
        holder.channelQualityText.setText(channelQuality.getChannelNumber());

        switch (channelQuality.getQuality()) {
            case GOOD:
                holder.channelQualityText.setBackgroundResource(R.drawable.rounded_quality_good);
                break;
            case MODERATE:
                holder.channelQualityText.setBackgroundResource(R.drawable.rounded_quality_moderate);
                break;
            case SEVERE:
                holder.channelQualityText.setBackgroundResource(R.drawable.rounded_quality_severe);
                break;
        }
    }

    @Override
    public int getItemCount() {
        return channelQualityList.size();
    }

    static class ChannelQualityViewHolder extends RecyclerView.ViewHolder {
        TextView channelQualityText;

        public ChannelQualityViewHolder(@NonNull View itemView) {
            super(itemView);
            channelQualityText = itemView.findViewById(R.id.channel_quality_text);
        }
    }
}