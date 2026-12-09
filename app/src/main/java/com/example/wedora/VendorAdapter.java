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

public class VendorAdapter extends RecyclerView.Adapter<VendorAdapter.VendorViewHolder> {

    public interface OnVendorActionListener {
        void onToggleStatus(VendorItem vendor);
        void onOpenBookingDialog(VendorItem vendor);
        void onDeleteVendor(VendorItem vendor);
    }

    private final List<VendorItem> vendorList;
    private final OnVendorActionListener listener;

    public VendorAdapter(List<VendorItem> vendorList, OnVendorActionListener listener) {
        this.vendorList = vendorList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VendorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vendor, parent, false);
        return new VendorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VendorViewHolder holder, int position) {
        VendorItem vendor = vendorList.get(position);
        holder.tvVendorCategory.setText(vendor.getCategory() != null ? vendor.getCategory().toUpperCase() : "VENDOR");
        holder.tvVendorRating.setText("★ " + vendor.getRating() + " • " + vendor.getCity());
        holder.tvVendorName.setText(vendor.getName());
        holder.tvVendorPrice.setText("Estimate: " + vendor.getPriceRange());

        String extraInfo = "";
        if (vendor.getBookedEvent() != null && !vendor.getBookedEvent().isEmpty()) {
            extraInfo = " • Event: " + vendor.getBookedEvent();
        }
        if (vendor.getRequestedDate() != null && !vendor.getRequestedDate().isEmpty()) {
            extraInfo += " (" + vendor.getRequestedDate() + ")";
        }
        holder.tvVendorSpecialty.setText("Specialty: " + vendor.getSpecialty() + extraInfo);

        String statusText = vendor.getBookingStatus() != null ? vendor.getBookingStatus() : "Shortlisted";
        boolean isConfirmed = "Confirmed".equalsIgnoreCase(statusText) || "Booked".equalsIgnoreCase(statusText);
        holder.tvVendorStatus.setText("Status: " + (isConfirmed ? "Confirmed ✓" : statusText));
        holder.btnToggleBookVendor.setText("Request Booking");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOpenBookingDialog(vendor);
        });

        holder.btnToggleBookVendor.setOnClickListener(v -> {
            if (listener != null) listener.onOpenBookingDialog(vendor);
        });

        holder.btnToggleBookVendor.setOnLongClickListener(v -> {
            if (listener != null) listener.onToggleStatus(vendor);
            return true;
        });

        holder.btnDeleteVendor.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteVendor(vendor);
        });
    }

    @Override
    public int getItemCount() {
        return vendorList.size();
    }

    static class VendorViewHolder extends RecyclerView.ViewHolder {
        TextView tvVendorCategory, tvVendorRating, tvVendorName, tvVendorPrice, tvVendorSpecialty, tvVendorStatus;
        MaterialButton btnToggleBookVendor;
        ImageButton btnDeleteVendor;

        public VendorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvVendorCategory = itemView.findViewById(R.id.tvVendorCategory);
            tvVendorRating = itemView.findViewById(R.id.tvVendorRating);
            tvVendorName = itemView.findViewById(R.id.tvVendorName);
            tvVendorPrice = itemView.findViewById(R.id.tvVendorPrice);
            tvVendorSpecialty = itemView.findViewById(R.id.tvVendorSpecialty);
            tvVendorStatus = itemView.findViewById(R.id.tvVendorStatus);
            btnToggleBookVendor = itemView.findViewById(R.id.btnToggleBookVendor);
            btnDeleteVendor = itemView.findViewById(R.id.btnDeleteVendor);
        }
    }
}