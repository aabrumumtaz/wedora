package com.example.wedora;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    public interface OnExpenseDeleteListener {
        void onDeleteExpense(ExpenseItem expense);
    }

    private final List<ExpenseItem> expenseList;
    private final OnExpenseDeleteListener deleteListener;

    public ExpenseAdapter(List<ExpenseItem> expenseList, OnExpenseDeleteListener deleteListener) {
        this.expenseList = expenseList;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        ExpenseItem item = expenseList.get(position);
        String cat = item.getCategory() != null ? item.getCategory().toUpperCase(Locale.ROOT) : "OTHER";
        String ev = item.getEventName() != null && !item.getEventName().isEmpty() ? item.getEventName() : "General";
        String dt = item.getDateStr() != null && !item.getDateStr().isEmpty() ? item.getDateStr() : "Recent";
        String formattedAmount = NumberFormat.getNumberInstance(Locale.US).format(item.getAmount());

        holder.tvExpenseCategoryBadge.setText(cat);
        holder.tvExpenseEventDate.setText(ev + " • " + dt);
        holder.tvExpenseTitle.setText(item.getTitle());
        holder.tvExpenseAmount.setText("PKR " + formattedAmount);

        holder.btnDeleteExpense.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onDeleteExpense(item);
        });
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        TextView tvExpenseCategoryBadge, tvExpenseEventDate, tvExpenseTitle, tvExpenseAmount;
        ImageButton btnDeleteExpense;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvExpenseCategoryBadge = itemView.findViewById(R.id.tvExpenseCategoryBadge);
            tvExpenseEventDate = itemView.findViewById(R.id.tvExpenseEventDate);
            tvExpenseTitle = itemView.findViewById(R.id.tvExpenseTitle);
            tvExpenseAmount = itemView.findViewById(R.id.tvExpenseAmount);
            btnDeleteExpense = itemView.findViewById(R.id.btnDeleteExpense);
        }
    }
}