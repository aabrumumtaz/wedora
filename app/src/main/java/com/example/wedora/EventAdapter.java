package com.example.wedora;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    public interface OnEventDeleteListener {
        void onDeleteClick(WeddingEvent event);
    }

    private final List<WeddingEvent> eventList;
    private final OnEventDeleteListener deleteListener;

    public EventAdapter(List<WeddingEvent> eventList, OnEventDeleteListener deleteListener) {
        this.eventList = eventList;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_wedding_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        WeddingEvent event = eventList.get(position);
        holder.tvEventTypeBadge.setText(event.getEventType() != null ? event.getEventType().toUpperCase() : "EVENT");
        holder.tvEventDateTime.setText(event.getDate() + " • " + event.getTime());
        holder.tvEventTitle.setText(event.getTitle());
        holder.tvEventVenue.setText("Venue: " + event.getVenue());
        holder.tvEventDressCode.setText("Dress Code: " + event.getDressCode());
        holder.tvEventAiNotes.setText("AI Heritage Note: " + event.getAiNotes());

        holder.btnDeleteEvent.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDeleteClick(event);
            }
        });
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView tvEventTypeBadge, tvEventDateTime, tvEventTitle, tvEventVenue, tvEventDressCode, tvEventAiNotes;
        ImageButton btnDeleteEvent;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEventTypeBadge = itemView.findViewById(R.id.tvEventTypeBadge);
            tvEventDateTime = itemView.findViewById(R.id.tvEventDateTime);
            tvEventTitle = itemView.findViewById(R.id.tvEventTitle);
            tvEventVenue = itemView.findViewById(R.id.tvEventVenue);
            tvEventDressCode = itemView.findViewById(R.id.tvEventDressCode);
            tvEventAiNotes = itemView.findViewById(R.id.tvEventAiNotes);
            btnDeleteEvent = itemView.findViewById(R.id.btnDeleteEvent);
        }
    }
}