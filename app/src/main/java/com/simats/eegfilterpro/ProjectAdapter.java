package com.simats.eegfilterpro;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder> {

    public interface OnProjectDeleteListener {
        void onProjectDelete(Project project);
    }

    private List<Project> projectList;
    private OnProjectDeleteListener deleteListener;

    public ProjectAdapter(List<Project> projectList, OnProjectDeleteListener deleteListener) {
        this.projectList = projectList;
        this.deleteListener = deleteListener;
    }

    public void updateData(List<Project> newProjectList) {
        this.projectList = newProjectList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_project, parent, false);
        return new ProjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectViewHolder holder, int position) {
        Project project = projectList.get(position);
        holder.projectTitle.setText(project.getTitle());
        holder.projectMetadata.setText(project.getMetadata());
        
        holder.deleteIcon.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(v.getContext())
                .setTitle("Delete Project")
                .setMessage("Are you sure you want to delete this project and all its data?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (deleteListener != null) {
                        deleteListener.onProjectDelete(project);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
        });
    }

    @Override
    public int getItemCount() {
        return projectList.size();
    }

    static class ProjectViewHolder extends RecyclerView.ViewHolder {
        TextView projectTitle;
        TextView projectMetadata;
        View deleteIcon;

        public ProjectViewHolder(@NonNull View itemView) {
            super(itemView);
            projectTitle = itemView.findViewById(R.id.project_title);
            projectMetadata = itemView.findViewById(R.id.project_metadata);
            deleteIcon = itemView.findViewById(R.id.project_delete);
        }
    }
}