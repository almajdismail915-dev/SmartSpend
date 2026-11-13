package com.example.myproject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private final List<Transaction> items = new ArrayList<>();

    public void setItems(List<Transaction> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged(); // fine for a prototype; DiffUtil can replace this later
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Transaction t = items.get(position);
        String title = t.getDescription() == null || t.getDescription().trim().isEmpty()
                ? t.getCategory() : t.getDescription();
        h.tvTitle.setText(title);
        h.tvSubtitle.setText(t.getCategory() + " · " + TransactionRepository.shortDate(t.getDate()));
        h.tvIcon.setText(t.getCategory().substring(0, 1));

        int color = ContextCompat.getColor(h.itemView.getContext(), t.isIncome() ? R.color.green : R.color.red);
        h.tvIcon.setTextColor(color);
        h.tvIcon.setBackgroundResource(t.isIncome() ? R.drawable.bg_icon_income : R.drawable.bg_icon_expense);
        h.tvAmount.setTextColor(color);
        h.tvAmount.setText((t.isIncome() ? "+" : "-") + TransactionRepository.money(t.getAmount()));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvIcon, tvTitle, tvSubtitle, tvAmount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIcon = itemView.findViewById(R.id.tvIcon);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            tvAmount = itemView.findViewById(R.id.tvAmount);
        }
    }
}