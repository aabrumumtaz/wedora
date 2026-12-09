package com.example.wedora;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ChecklistAdapter extends RecyclerView.Adapter<ChecklistAdapter.ChecklistViewHolder> {

    public interface OnChecklistActionListener {
        void onToggleCompleted(ChecklistItem item, boolean isChecked);
        void onDeleteItem(ChecklistItem item);
    }

    private final List<ChecklistItem> itemList;
    private final OnChecklistActionListener listener;

    public ChecklistAdapter(List<ChecklistItem> itemList, OnChecklistActionListener listener) {
        this.itemList = itemList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ChecklistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_checklist, parent, false);
        return new ChecklistViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChecklistViewHolder holder, int position) {
        ChecklistItem item = itemList.get(position);

        holder.tvChecklistTitle.setText(item.getTaskTitle());

        String formattedCost = NumberFormat.getNumberInstance(Locale.US).format(item.getEstimatedCost());
        String cat = item.getCategory() != null ? item.getCategory().toUpperCase() : "GENERAL";
        holder.tvChecklistMeta.setText(cat + " • PKR " + formattedCost);

        if (item.isCompleted()) {
            holder.tvChecklistTitle.setPaintFlags(holder.tvChecklistTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvChecklistTitle.setPaintFlags(holder.tvChecklistTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        holder.cbTaskCompleted.setOnCheckedChangeListener(null);
        holder.cbTaskCompleted.setChecked(item.isCompleted());
        holder.cbTaskCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                listener.onToggleCompleted(item, isChecked);
            }
        });

        holder.btnDeleteChecklist.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteItem(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    static class ChecklistViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbTaskCompleted;
        TextView tvChecklistTitle, tvChecklistMeta;
        ImageButton btnDeleteChecklist;

        public ChecklistViewHolder(@NonNull View itemView) {
            super(itemView);
            cbTaskCompleted = itemView.findViewById(R.id.cbTaskCompleted);
            tvChecklistTitle = itemView.findViewById(R.id.tvChecklistTitle);
            tvChecklistMeta = itemView.findViewById(R.id.tvChecklistMeta);
            btnDeleteChecklist = itemView.findViewById(R.id.btnDeleteChecklist);
        }
    }
}