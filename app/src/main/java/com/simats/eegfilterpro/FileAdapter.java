package com.simats.eegfilterpro;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FileAdapter extends RecyclerView.Adapter<FileAdapter.FileViewHolder> {

    private final List<String> files;
    private final OnFileClickListener listener;

    public interface OnFileClickListener {
        void onFileClick(String filename);
    }

    public FileAdapter(List<String> files, OnFileClickListener listener) {
        this.files = files;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FileViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_saved_file, parent, false);
        return new FileViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FileViewHolder holder, int position) {
        String filename = files.get(position);
        holder.filenameText.setText(filename);
        
        // Parse format and simulated date from filename if it follows the pattern EEG_Filtered_{timestamp}.ext
        String details = "Saved File";
        try {
            int extDot = filename.lastIndexOf('.');
            String format = extDot != -1 ? filename.substring(extDot).toUpperCase() : "Unknown";
            
            long timestamp = System.currentTimeMillis(); // Fallback
            String[] parts = filename.split("_");
            if (parts.length >= 3) {
                String timePart = parts[2];
                if (extDot != -1 && timePart.contains(".")) {
                    timePart = timePart.substring(0, timePart.indexOf('.'));
                }
                timestamp = Long.parseLong(timePart);
            }
            
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault());
            String dateStr = sdf.format(new java.util.Date(timestamp));
            details = dateStr + "  •  " + format;
        } catch (Exception e) {
            // Ignore parsing errors
        }
        
        if (holder.fileDetailsText != null) {
            holder.fileDetailsText.setText(details);
        }
        
        holder.itemView.setOnClickListener(v -> listener.onFileClick(filename));
    }

    @Override
    public int getItemCount() {
        return files.size();
    }

    static class FileViewHolder extends RecyclerView.ViewHolder {
        TextView filenameText;
        TextView fileDetailsText;

        public FileViewHolder(@NonNull View itemView) {
            super(itemView);
            filenameText = itemView.findViewById(R.id.filename_text);
            fileDetailsText = itemView.findViewById(R.id.file_details_text);
        }
    }
}
