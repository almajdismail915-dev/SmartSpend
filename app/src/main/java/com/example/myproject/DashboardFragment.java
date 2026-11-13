package com.example.myproject;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;

public class DashboardFragment extends Fragment {

    private TextView tvRemaining, tvSpentOf, tvPercent, tvIncome, tvExpenses;
    private LinearProgressIndicator progressBudget;
    private final TransactionAdapter adapter = new TransactionAdapter();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_dashboard, container, false);
        tvRemaining = v.findViewById(R.id.tvRemaining);
        tvSpentOf = v.findViewById(R.id.tvSpentOf);
        tvPercent = v.findViewById(R.id.tvPercent);
        tvIncome = v.findViewById(R.id.tvIncome);
        tvExpenses = v.findViewById(R.id.tvExpenses);
        progressBudget = v.findViewById(R.id.progressBudget);

        RecyclerView rv = v.findViewById(R.id.rvRecent);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        v.findViewById(R.id.tvSeeAll).setOnClickListener(x ->
                ((MainActivity) requireActivity()).navigateTo(R.id.nav_transactions));
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh(); // also runs when coming back from Add Transaction
    }

    private void refresh() {
        String month = TransactionRepository.CURRENT_MONTH;
        double income = TransactionRepository.totalIncome(month);
        double expenses = TransactionRepository.totalExpenses(month);
        double limit = TransactionRepository.totalBudget();
        double remaining = limit - expenses;
        int percent = limit > 0 ? (int) Math.round(expenses / limit * 100) : 0;

        tvRemaining.setText(TransactionRepository.moneyShort(remaining));
        tvSpentOf.setText("Spent " + Math.round(expenses) + " of " + Math.round(limit) + " JOD");
        tvPercent.setText(percent + "%");
        progressBudget.setProgressCompat(Math.min(percent, 100), true);
        tvIncome.setText(TransactionRepository.moneyShort(income));
        tvExpenses.setText(TransactionRepository.moneyShort(expenses));

        List<Transaction> all = TransactionRepository.getAll();
        adapter.setItems(all.subList(0, Math.min(4, all.size())));
    }
}