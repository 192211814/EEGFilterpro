package com.simats.eegfilterpro;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MultiChannelAdapter extends RecyclerView.Adapter<MultiChannelAdapter.ViewHolder> {

    private final List<String> channels;

    public MultiChannelAdapter(List<String> channels) {
        this.channels = channels;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_channel, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.channelName.setText(channels.get(position));
    }

    @Override
    public int getItemCount() {
        return channels.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public final TextView channelName;

        public ViewHolder(View view) {
            super(view);
            channelName = view.findViewById(R.id.tvChannelLabel);
        }
    }
}
