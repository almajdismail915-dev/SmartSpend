package com.example.myproject;

import androidx.fragment.app.Fragment;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransactionsFragment extends Fragment {

    private final TransactionAdapter adapter = new TransactionAdapter();
    private TextInputEditText etSearch;
    private ChipGroup chipType;
    private Spinner spinnerDate;
    private TextView tvCount, tvEmpty;
    private RecyclerView rv;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_transactions, container, false);
        etSearch = v.findViewById(R.id.etSearch);
        chipType = v.findViewById(R.id.chipType);
        spinnerDate = v.findViewById(R.id.spinnerDate);
        tvCount = v.findViewById(R.id.tvCount);
        tvEmpty = v.findViewById(R.id.tvEmpty);
        rv = v.findViewById(R.id.rvTransactions);

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        spinnerDate.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"All time", "This month"}));

        // Re-apply filters whenever any control changes
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { applyFilters(); }
            @Override public void afterTextChanged(Editable s) { }
        });
        chipType.setOnCheckedStateChangeListener((group, checkedIds) -> applyFilters());
        spinnerDate.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View view, int pos, long id) { applyFilters(); }
            @Override public void onNothingSelected(AdapterView<?> p) { }
        });
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        applyFilters();
    }

    private void applyFilters() {
        String query = etSearch.getText() == null ? ""
                : etSearch.getText().toString().trim().toLowerCase(Locale.US);
        int checked = chipType.getCheckedChipId();
        boolean thisMonthOnly = spinnerDate.getSelectedItemPosition() == 1;

        List<Transaction> result = new ArrayList<>();
        for (Transaction t : TransactionRepository.getAll()) {
            if (checked == R.id.chipIncome && !t.isIncome()) continue;
            if (checked == R.id.chipExpense && t.isIncome()) continue;
            if (thisMonthOnly && !t.getDate().startsWith(TransactionRepository.CURRENT_MONTH)) continue;
            if (!query.isEmpty()) {
                String text = (t.getDescription() + " " + t.getCategory()).toLowerCase(Locale.US);
                if (!text.contains(query)) continue;
            }
            result.add(t);
        }
        adapter.setItems(result);
        tvCount.setText("Showing " + result.size() + " transactions");
        tvEmpty.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
        rv.setVisibility(result.isEmpty() ? View.GONE : View.VISIBLE);
    }
}