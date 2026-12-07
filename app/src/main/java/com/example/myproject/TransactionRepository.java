package com.example.myproject;

import android.content.Context;
import android.database.Cursor;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TransactionRepository {

    public static final String CURRENT_MONTH = "2026-11";

    public static final String[] EXPENSE_CATEGORIES =
            {"Food", "Transport", "Shopping", "Bills", "Other"};

    public static final String[] INCOME_CATEGORIES =
            {"Salary", "Gift", "Other"};

    private static final Map<String, Double> budgetLimits = new LinkedHashMap<>();
    private static DatabaseHelper db;

    static {
        budgetLimits.put("Food", 250.0);
        budgetLimits.put("Transport", 120.0);
        budgetLimits.put("Shopping", 150.0);
        budgetLimits.put("Bills", 130.0);
    }

    private TransactionRepository() { }

    public static void init(Context context) {
        if (db != null) return;

        db = new DatabaseHelper(context.getApplicationContext());

        if (db.countTransactions() == 0) {
            seedSampleData();
        }
    }

    private static void seedSampleData() {
        add(Transaction.INCOME, "Salary", 850, "2026-11-01", "Monthly Salary");
        add(Transaction.EXPENSE, "Food", 110, "2026-11-02", "Grocery Store");
        add(Transaction.EXPENSE, "Food", 70, "2026-11-03", "Restaurant");
        add(Transaction.EXPENSE, "Transport", 60, "2026-11-02", "Fuel");
        add(Transaction.EXPENSE, "Transport", 35, "2026-11-04", "Taxi");
        add(Transaction.EXPENSE, "Shopping", 120, "2026-11-05", "Clothing");
        add(Transaction.EXPENSE, "Bills", 45, "2026-11-01", "Electricity Bill");
        add(Transaction.EXPENSE, "Bills", 25, "2026-11-01", "Internet Bill");
        add(Transaction.EXPENSE, "Transport", 15, "2026-10-29", "Taxi");
    }

    public static boolean add(String type, String category, double amount,
                              String date, String description) {
        return db.addTransaction(amount, type, category, date, description);
    }
    public static boolean update(int id, String type, String category,
                                 double amount, String date, String description) {
        return db.updateTransaction(id, amount, type, category, date, description);
    }
    public static boolean delete(int transactionId) {
        return db.deleteTransaction(transactionId);
    }

    public static List<Transaction> getAll() {
        List<Transaction> list = new ArrayList<>();

        try (Cursor c = db.getAllTransactions()) {
            int iId = c.getColumnIndexOrThrow(DatabaseHelper.COL_ID);
            int iAmount = c.getColumnIndexOrThrow(DatabaseHelper.COL_AMOUNT);
            int iType = c.getColumnIndexOrThrow(DatabaseHelper.COL_TYPE);
            int iCategory = c.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY);
            int iDate = c.getColumnIndexOrThrow(DatabaseHelper.COL_DATE);
            int iDesc = c.getColumnIndexOrThrow(DatabaseHelper.COL_DESC);

            while (c.moveToNext()) {
                String desc = c.getString(iDesc);

                list.add(new Transaction(
                        c.getInt(iId),
                        c.getDouble(iAmount),
                        c.getString(iType),
                        c.getString(iCategory),
                        c.getString(iDate),
                        desc == null ? "" : desc
                ));
            }
        }

        return list;
    }

    public static double totalIncome(String month) {
        return db.sumByType(Transaction.INCOME, month);
    }

    public static double totalExpenses(String month) {
        return db.sumByType(Transaction.EXPENSE, month);
    }

    public static double spentIn(String category, String month) {
        return db.sumExpenseByCategory(category, month);
    }

    public static Map<String, Double> getBudgetLimits() {
        return budgetLimits;
    }

    public static double totalBudget() {
        double sum = 0;

        for (double value : budgetLimits.values()) {
            sum += value;
        }

        return sum;
    }

    public static String money(double value) {
        return String.format(Locale.US, "%.2f JOD", value);
    }

    public static String moneyShort(double value) {
        return String.format(Locale.US, "%.0f JOD", value);
    }

    public static String shortDate(String iso) {
        return reformat(iso, "dd MMM");
    }

    public static String longDate(String iso) {
        return reformat(iso, "dd MMM yyyy");
    }

    private static String reformat(String iso, String pattern) {
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso);
            return new SimpleDateFormat(pattern, Locale.US).format(date);
        } catch (ParseException e) {
            return iso;
        }
    }
}
