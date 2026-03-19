package com.simats.eegfilterpro;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StudyAdapter extends RecyclerView.Adapter<StudyAdapter.StudyViewHolder> {

    public interface OnStudyDeleteListener {
        void onStudyDelete(Study study);
    }

    private List<Study> studyList;
    private OnStudyDeleteListener deleteListener;

    public StudyAdapter(List<Study> studyList, OnStudyDeleteListener deleteListener) {
        this.studyList = studyList;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public StudyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_study, parent, false);
        return new StudyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudyViewHolder holder, int position) {
        Study study = studyList.get(position);
        holder.studyTitle.setText(study.getTitle());
        holder.studyCreationDate.setText(study.getCreationDate());
        
        holder.itemContent.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ProjectOverviewActivity.class);
            v.getContext().startActivity(intent);
        });

        holder.deleteIcon.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(v.getContext())
                .setTitle("Delete Project")
                .setMessage("Are you sure you want to delete this project and all its data?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (deleteListener != null) {
                        deleteListener.onStudyDelete(study);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
        });
    }

    @Override
    public int getItemCount() {
        return studyList.size();
    }

    public void updateData(List<Study> newStudyList) {
        studyList.clear();
        studyList.addAll(newStudyList);
        notifyDataSetChanged();
    }

    static class StudyViewHolder extends RecyclerView.ViewHolder {
        TextView studyTitle;
        TextView studyCreationDate;
        View deleteIcon;
        View itemContent;

        public StudyViewHolder(@NonNull View itemView) {
            super(itemView);
            studyTitle = itemView.findViewById(R.id.study_title);
            studyCreationDate = itemView.findViewById(R.id.study_creation_date);
            deleteIcon = itemView.findViewById(R.id.study_delete);
            itemContent = itemView; // Or more specific if needed
        }
    }
}