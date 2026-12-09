package com.example.wedora;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class MoodboardAdapter extends RecyclerView.Adapter<MoodboardAdapter.MoodViewHolder> {

    public interface OnMoodDeleteListener {
        void onDeleteMood(MoodboardItem item);
    }

    private final List<MoodboardItem> moodList;
    private final OnMoodDeleteListener deleteListener;

    public MoodboardAdapter(List<MoodboardItem> moodList, OnMoodDeleteListener deleteListener) {
        this.moodList = moodList;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public MoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_moodboard, parent, false);
        return new MoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MoodViewHolder holder, int position) {
        MoodboardItem item = moodList.get(position);
        String cat = item.getCategory() != null ? item.getCategory().toUpperCase(Locale.ROOT) : "INSPO";

        holder.tvMoodCategory.setText(cat);
        holder.tvMoodTitle.setText(item.getTitle());
        holder.tvMoodNotes.setText(item.getNotes() != null && !item.getNotes().isEmpty()
                ? item.getNotes()
                : "Saved bridal/event inspiration");

        holder.ivMoodboardPhoto.setImageResource(android.R.drawable.ic_menu_gallery);
        if (item.getImageUri() != null && !item.getImageUri().isEmpty()) {
            try {
                holder.ivMoodboardPhoto.setImageURI(Uri.parse(item.getImageUri()));
            } catch (Exception ignored) {
                holder.ivMoodboardPhoto.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        }

        holder.btnDeleteMood.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onDeleteMood(item);
        });
    }

    @Override
    public int getItemCount() {
        return moodList.size();
    }

    static class MoodViewHolder extends RecyclerView.ViewHolder {
        ImageView ivMoodboardPhoto;
        TextView tvMoodCategory, tvMoodTitle, tvMoodNotes;
        ImageButton btnDeleteMood;

        public MoodViewHolder(@NonNull View itemView) {
            super(itemView);
            ivMoodboardPhoto = itemView.findViewById(R.id.ivMoodboardPhoto);
            tvMoodCategory = itemView.findViewById(R.id.tvMoodCategory);
            tvMoodTitle = itemView.findViewById(R.id.tvMoodTitle);
            tvMoodNotes = itemView.findViewById(R.id.tvMoodNotes);
            btnDeleteMood = itemView.findViewById(R.id.btnDeleteMood);
        }
    }
}