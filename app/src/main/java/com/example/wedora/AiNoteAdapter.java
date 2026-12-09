package com.example.wedora;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AiNoteAdapter extends RecyclerView.Adapter<AiNoteAdapter.AiNoteViewHolder> {

    public interface OnNoteDeleteListener {
        void onDeleteNote(AiAdviceNote note);
    }

    private final List<AiAdviceNote> noteList;
    private final OnNoteDeleteListener listener;

    public AiNoteAdapter(List<AiAdviceNote> noteList, OnNoteDeleteListener listener) {
        this.noteList = noteList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AiNoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ai_note, parent, false);
        return new AiNoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AiNoteViewHolder holder, int position) {
        AiAdviceNote note = noteList.get(position);
        holder.tvSavedTopic.setText(note.getPromptTopic() != null ? note.getPromptTopic().toUpperCase() : "AI NOTE");
        holder.tvSavedAdvice.setText(note.getAdviceText());

        holder.btnDeleteAiNote.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteNote(note);
            }
        });
    }

    @Override
    public int getItemCount() {
        return noteList.size();
    }

    static class AiNoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvSavedTopic, tvSavedAdvice;
        ImageButton btnDeleteAiNote;

        public AiNoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSavedTopic = itemView.findViewById(R.id.tvSavedTopic);
            tvSavedAdvice = itemView.findViewById(R.id.tvSavedAdvice);
            btnDeleteAiNote = itemView.findViewById(R.id.btnDeleteAiNote);
        }
    }
}