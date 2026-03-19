package com.simats.eegfilterpro;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

/**
 * Adapter specifically for selecting one or more EEG channels in a grid.
 */
public class SelectChannelAdapter extends RecyclerView.Adapter<SelectChannelAdapter.ViewHolder> {

    private final List<ChannelData> channels;
    private final OnSelectionChangedListener listener;

    public interface OnSelectionChangedListener {
        void onSelectionChanged(int count);
    }

    public SelectChannelAdapter(List<ChannelData> channels, OnSelectionChangedListener listener) {
        this.channels = channels;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_select_channel, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChannelData channel = channels.get(position);
        holder.tvLabel.setText(channel.label);
        holder.checkBox.setChecked(channel.isSelected);
        
        // Highlight when selected
        if (channel.isSelected) {
            holder.card.setStrokeColor(0xFF2563EB); // Royal Blue
            holder.card.setStrokeWidth(4);
            holder.card.setCardBackgroundColor(0xFFEFF6FF); // Light Blue
        } else {
            holder.card.setStrokeColor(0xFFE2E8F0);
            holder.card.setStrokeWidth(1);
            holder.card.setCardBackgroundColor(0xFFFFFFFF);
        }

        holder.itemView.setOnClickListener(v -> {
            channel.isSelected = !channel.isSelected;
            notifyItemChanged(position);
            updateCount();
        });
    }

    private void updateCount() {
        if (listener != null) {
            int selectedCount = 0;
            for (ChannelData c : channels) {
                if (c.isSelected) selectedCount++;
            }
            listener.onSelectionChanged(selectedCount);
        }
    }

    @Override
    public int getItemCount() {
        return channels.size();
    }

    public void selectAll(boolean select) {
        for (ChannelData c : channels) {
            c.isSelected = select;
        }
        notifyDataSetChanged();
        updateCount();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public final TextView tvLabel;
        public final CheckBox checkBox;
        public final MaterialCardView card;

        public ViewHolder(View view) {
            super(view);
            tvLabel = view.findViewById(R.id.tv_channel_label);
            checkBox = view.findViewById(R.id.cb_channel);
            card = view.findViewById(R.id.card_select_channel);
        }
    }
}
