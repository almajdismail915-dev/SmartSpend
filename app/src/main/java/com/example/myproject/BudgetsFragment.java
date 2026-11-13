package com.example.myproject;

import androidx.fragment.app.Fragment;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.Map;

public class BudgetsFragment extends Fragment {

    private TextView tvTotalBudget, tvSpent, tvRemainingBudget;
    private LinearProgressIndicator progressTotal;
    private LinearLayout categoryContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_budgets, container, false);
        tvTotalBudget = v.findViewById(R.id.tvTotalBudget);
        tvSpent = v.findViewById(R.id.tvSpent);
        tvRemainingBudget = v.findViewById(R.id.tvRemainingBudget);
        progressTotal = v.findViewById(R.id.progressTotal);
        categoryContainer = v.findViewById(R.id.categoryContainer);
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        String month = TransactionRepository.CURRENT_MONTH;
        double limit = TransactionRepository.totalBudget();
        double spent = TransactionRepository.totalExpenses(month);
        int percent = limit > 0 ? (int) Math.round(spent / limit * 100) : 0;

        tvTotalBudget.setText(TransactionRepository.moneyShort(limit));
        tvSpent.setText(TransactionRepository.moneyShort(spent));
        tvRemainingBudget.setText(TransactionRepository.moneyShort(limit - spent));
        progressTotal.setProgressCompat(Math.min(percent, 100), true);

        categoryContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (Map.Entry<String, Double> e : TransactionRepository.getBudgetLimits().entrySet()) {
            String category = e.getKey();
            double catLimit = e.getValue();
            double catSpent = TransactionRepository.spentIn(category, month);
            int p = (int) Math.round(catSpent / catLimit * 100);

            View row = inflater.inflate(R.layout.item_budget, categoryContainer, false);
            ((TextView) row.findViewById(R.id.tvCategory)).setText(category);
            ((TextView) row.findViewById(R.id.tvAmounts)).setText(
                    Math.round(catSpent) + " / " + Math.round(catLimit) + " JOD");
            ((TextView) row.findViewById(R.id.tvLeft)).setText(
                    p + "% used · " + Math.round(catLimit - catSpent) + " JOD left");

            LinearProgressIndicator bar = row.findViewById(R.id.progressCategory);
            bar.setProgressCompat(Math.min(p, 100), true);
            if (p >= 100) { // over budget -> red
                bar.setIndicatorColor(ContextCompat.getColor(requireContext(), R.color.red));
            }
            categoryContainer.addView(row);
        }
    }
}