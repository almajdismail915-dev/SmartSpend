package com.example.myproject;

import androidx.fragment.app.Fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;

public class ReportsFragment extends Fragment {

    private static final int[] PALETTE = {
            Color.parseColor("#0B6E4F"), Color.parseColor("#2FA37A"),
            Color.parseColor("#8BCDB2"), Color.parseColor("#C9E6D9"),
            Color.parseColor("#9AA8A1")};

    private TextView tvIncomeValue, tvExpenseValue, tvSaved, tvTopCategory, tvBudgetUsed;
    private LinearProgressIndicator barIncome, barExpense;
    private DonutChartView donut;
    private LinearLayout legendContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_reports, container, false);
        tvIncomeValue = v.findViewById(R.id.tvIncomeValue);
        tvExpenseValue = v.findViewById(R.id.tvExpenseValue);
        tvSaved = v.findViewById(R.id.tvSaved);
        tvTopCategory = v.findViewById(R.id.tvTopCategory);
        tvBudgetUsed = v.findViewById(R.id.tvBudgetUsed);
        barIncome = v.findViewById(R.id.barIncome);
        barExpense = v.findViewById(R.id.barExpense);
        donut = v.findViewById(R.id.donut);
        legendContainer = v.findViewById(R.id.legendContainer);
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        String month = TransactionRepository.CURRENT_MONTH;
        double income = TransactionRepository.totalIncome(month);
        double expenses = TransactionRepository.totalExpenses(month);

        // Income vs expenses (income = 100% bar)
        tvIncomeValue.setText("Income: " + TransactionRepository.moneyShort(income));
        tvExpenseValue.setText("Expenses: " + TransactionRepository.moneyShort(expenses));
        barIncome.setProgressCompat(100, true);
        barExpense.setProgressCompat(income > 0 ? (int) Math.round(expenses / income * 100) : 0, true);

        // Donut + legend (only categories with spending)
        List<Float> values = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        legendContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        String topCategory = "-";
        double topValue = 0;
        int i = 0;
        for (String category : TransactionRepository.EXPENSE_CATEGORIES) {
            double spent = TransactionRepository.spentIn(category, month);
            if (spent <= 0) continue;
            int color = PALETTE[i % PALETTE.length];
            values.add((float) spent);
            colors.add(color);

            View row = inflater.inflate(R.layout.item_legend, legendContainer, false);
            row.findViewById(R.id.dot).setBackgroundColor(color);
            ((TextView) row.findViewById(R.id.tvName)).setText(category);
            ((TextView) row.findViewById(R.id.tvValue)).setText(String.valueOf(Math.round(spent)));
            legendContainer.addView(row);

            if (spent > topValue) { topValue = spent; topCategory = category; }
            i++;
        }
        float[] v = new float[values.size()];
        int[] c = new int[colors.size()];
        for (int k = 0; k < v.length; k++) { v[k] = values.get(k); c[k] = colors.get(k); }
        donut.setData(v, c);

        // Monthly summary
        double limit = TransactionRepository.totalBudget();
        tvSaved.setText("Total saved: " + TransactionRepository.moneyShort(income - expenses));
        tvTopCategory.setText("Top category: " + topCategory
                + (expenses > 0 ? " (" + Math.round(topValue / expenses * 100) + "%)" : ""));
        tvBudgetUsed.setText("Budget used: " + (limit > 0 ? Math.round(expenses / limit * 100) : 0) + "%");
    }
}