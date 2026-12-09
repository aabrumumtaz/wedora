package com.example.wedora;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class GuestAdapter extends RecyclerView.Adapter<GuestAdapter.GuestViewHolder> {

    public interface OnGuestActionListener {
        void onRsvpChange(GuestItem guest, String newStatus);
        void onDeleteGuest(GuestItem guest);
    }

    private final List<GuestItem> guestList;
    private final OnGuestActionListener listener;

    public GuestAdapter(List<GuestItem> guestList, OnGuestActionListener listener) {
        this.guestList = guestList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public GuestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_guest, parent, false);
        return new GuestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GuestViewHolder holder, int position) {
        GuestItem guest = guestList.get(position);

        String status = guest.getRsvpStatus() != null ? guest.getRsvpStatus().toUpperCase() : "PENDING";
        String ev = guest.getAssignedEvent() != null ? guest.getAssignedEvent().toUpperCase() : "ALL EVENTS";
        String type = guest.getGuestType() != null ? guest.getGuestType().toUpperCase() : "FAMILY";

        holder.tvGuestRsvpBadge.setText(status);
        holder.tvGuestEventType.setText(ev + " • " + type);
        holder.tvGuestName.setText(guest.getName());
        holder.tvGuestPhone.setText("Phone: " + (guest.getPhone() != null && !guest.getPhone().isEmpty() ? guest.getPhone() : "Not provided"));

        holder.btnRsvpAccepted.setOnClickListener(v -> {
            if (listener != null) listener.onRsvpChange(guest, "Accepted");
        });
        holder.btnRsvpPending.setOnClickListener(v -> {
            if (listener != null) listener.onRsvpChange(guest, "Pending");
        });
        holder.btnRsvpDeclined.setOnClickListener(v -> {
            if (listener != null) listener.onRsvpChange(guest, "Declined");
        });
        holder.btnDeleteGuest.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteGuest(guest);
        });
    }

    @Override
    public int getItemCount() {
        return guestList.size();
    }

    static class GuestViewHolder extends RecyclerView.ViewHolder {
        TextView tvGuestRsvpBadge, tvGuestEventType, tvGuestName, tvGuestPhone;
        MaterialButton btnRsvpAccepted, btnRsvpPending, btnRsvpDeclined;
        ImageButton btnDeleteGuest;

        public GuestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvGuestRsvpBadge = itemView.findViewById(R.id.tvGuestRsvpBadge);
            tvGuestEventType = itemView.findViewById(R.id.tvGuestEventType);
            tvGuestName = itemView.findViewById(R.id.tvGuestName);
            tvGuestPhone = itemView.findViewById(R.id.tvGuestPhone);
            btnRsvpAccepted = itemView.findViewById(R.id.btnRsvpAccepted);
            btnRsvpPending = itemView.findViewById(R.id.btnRsvpPending);
            btnRsvpDeclined = itemView.findViewById(R.id.btnRsvpDeclined);
            btnDeleteGuest = itemView.findViewById(R.id.btnDeleteGuest);
        }
    }
}