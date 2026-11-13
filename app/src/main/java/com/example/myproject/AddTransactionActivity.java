package com.example.myproject;


import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class AddTransactionActivity extends AppCompatActivity {

    private MaterialButtonToggleGroup toggleType;
    private TextInputLayout tilAmount;
    private TextInputEditText etAmount, etDate, etDescription;
    private ChipGroup chipCategories;
    private String selectedDateIso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish()); // back = cancel

        toggleType = findViewById(R.id.toggleType);
        tilAmount = findViewById(R.id.tilAmount);
        etAmount = findViewById(R.id.etAmount);
        etDate = findViewById(R.id.etDate);
        etDescription = findViewById(R.id.etDescription);
        chipCategories = findViewById(R.id.chipCategories);

        toggleType.check(R.id.btnExpense);
        toggleType.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) loadCategories(); // categories depend on Income/Expense
        });
        loadCategories();

        // Default date = today
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        selectedDateIso = iso.format(new Date());
        etDate.setText(TransactionRepository.longDate(selectedDateIso));
        etDate.setOnClickListener(v -> showDatePicker());

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void loadCategories() {
        chipCategories.removeAllViews();
        boolean income = toggleType.getCheckedButtonId() == R.id.btnIncome;
        String[] names = income ? TransactionRepository.INCOME_CATEGORIES
                : TransactionRepository.EXPENSE_CATEGORIES;
        for (String name : names) {
            Chip chip = new Chip(this);
            chip.setId(View.generateViewId());
            chip.setText(name);
            chip.setCheckable(true);
            chipCategories.addView(chip);
        }
    }

    private void showDatePicker() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select date")
                .build();
        picker.addOnPositiveButtonClickListener(selection -> {
            SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            iso.setTimeZone(TimeZone.getTimeZone("UTC")); // picker returns UTC midnight
            selectedDateIso = iso.format(new Date(selection));
            etDate.setText(TransactionRepository.longDate(selectedDateIso));
        });
        picker.show(getSupportFragmentManager(), "date_picker");
    }

    private void save() {
        // 1) Validate amount
        String raw = etAmount.getText() == null ? "" : etAmount.getText().toString().trim();
        double amount;
        try {
            amount = Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            tilAmount.setError("Enter a valid amount");
            return;
        }
        if (amount <= 0) {
            tilAmount.setError("Amount must be greater than 0");
            return;
        }
        tilAmount.setError(null);

        // 2) Validate category
        int chipId = chipCategories.getCheckedChipId();
        if (chipId == View.NO_ID) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }
        String category = ((Chip) findViewById(chipId)).getText().toString();

        // 3) Build and save
        String type = toggleType.getCheckedButtonId() == R.id.btnIncome
                ? Transaction.INCOME : Transaction.EXPENSE;
        String description = etDescription.getText() == null
                ? "" : etDescription.getText().toString().trim();

        TransactionRepository.add(type, category, amount, selectedDateIso, description);
        Toast.makeText(this, "Transaction saved", Toast.LENGTH_SHORT).show();
        finish(); // returns to the previous screen, which refreshes in onResume()
    }
}