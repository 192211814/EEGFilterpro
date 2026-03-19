package com.simats.eegfilterpro;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.simats.eegfilterpro.api.ApiModels;

import java.util.List;

public class RecentFileAdapter extends RecyclerView.Adapter<RecentFileAdapter.FileViewHolder> {

    private List<ApiModels.FileInfo> fileList;
    private OnFileClickListener listener;

    public interface OnFileClickListener {
        void onFileClick(ApiModels.FileInfo file);
        void onDeleteClick(ApiModels.FileInfo file);
    }

    public RecentFileAdapter(List<ApiModels.FileInfo> fileList, OnFileClickListener listener) {
        this.fileList = fileList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FileViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recent_file, parent, false);
        return new FileViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FileViewHolder holder, int position) {
        ApiModels.FileInfo file = fileList.get(position);
        holder.fileName.setText(file.filename);
        holder.fileSize.setText(String.format("%.2f MB", file.sizeMb));

        holder.itemView.setOnClickListener(v -> listener.onFileClick(file));
        holder.deleteButton.setOnClickListener(v -> listener.onDeleteClick(file));
    }

    @Override
    public int getItemCount() {
        return fileList != null ? fileList.size() : 0;
    }

    public void updateList(List<ApiModels.FileInfo> newList) {
        this.fileList = newList;
        notifyDataSetChanged();
    }

    static class FileViewHolder extends RecyclerView.ViewHolder {
        TextView fileName;
        TextView fileSize;
        ImageButton deleteButton;

        public FileViewHolder(@NonNull View itemView) {
            super(itemView);
            fileName = itemView.findViewById(R.id.textViewFileName);
            fileSize = itemView.findViewById(R.id.textViewFileSize);
            deleteButton = itemView.findViewById(R.id.buttonDelete);
        }
    }
}
