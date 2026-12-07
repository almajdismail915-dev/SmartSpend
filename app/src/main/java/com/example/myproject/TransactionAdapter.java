
package com.example.myproject;

import android.app.AlertDialog;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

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
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Transaction t = items.get(position);

        String title = t.getDescription() == null || t.getDescription().trim().isEmpty()
                ? t.getCategory() : t.getDescription();

        h.tvTitle.setText(title);
        h.tvSubtitle.setText(t.getCategory() + " · " +
                TransactionRepository.shortDate(t.getDate()));

        h.tvIcon.setText(t.getCategory().substring(0, 1));

        int color = ContextCompat.getColor(
                h.itemView.getContext(),
                t.isIncome() ? R.color.green : R.color.red
        );

        h.tvIcon.setTextColor(color);
        h.tvIcon.setBackgroundResource(
                t.isIncome() ? R.drawable.bg_icon_income : R.drawable.bg_icon_expense
        );

        h.tvAmount.setTextColor(color);
        h.tvAmount.setText(
                (t.isIncome() ? "+" : "-") +
                        TransactionRepository.money(t.getAmount())
        );

        // Normal click: Edit transaction
        h.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), AddTransactionActivity.class);

            intent.putExtra("transaction_id", t.getTransactionId());
            intent.putExtra("transaction_type",
                    t.isIncome() ? Transaction.INCOME : Transaction.EXPENSE);
            intent.putExtra("transaction_category", t.getCategory());
            intent.putExtra("transaction_amount", t.getAmount());
            intent.putExtra("transaction_date", t.getDate());
            intent.putExtra("transaction_description", t.getDescription());

            v.getContext().startActivity(intent);
        });

        // Long click: Delete transaction
        h.itemView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Delete Transaction")
                    .setMessage("Are you sure you want to delete this transaction?")
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .setPositiveButton("Delete", (dialog, which) -> {

                        boolean deleted =
                                TransactionRepository.delete(t.getTransactionId());

                        if (deleted) {
                            items.remove(t);
                            notifyDataSetChanged();

                            Toast.makeText(v.getContext(),
                                    "Transaction deleted",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(v.getContext(),
                                    "Could not delete transaction",
                                    Toast.LENGTH_SHORT).show();
                        }
                    })
                    .show();

            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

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
