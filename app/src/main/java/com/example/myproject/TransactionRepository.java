package com.example.myproject;


import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Temporary in-memory data source (M2 prototype). Data resets when the app is killed. */
public class TransactionRepository {

    /** Fixed "current month" so the sample numbers always match the design. */
    public static final String CURRENT_MONTH = "2026-11";

    public static final String[] EXPENSE_CATEGORIES = {"Food", "Transport", "Shopping", "Bills", "Other"};
    public static final String[] INCOME_CATEGORIES = {"Salary", "Gift", "Other"};

    private static final List<Transaction> data = new ArrayList<>();
    private static final Map<String, Double> budgetLimits = new LinkedHashMap<>();
    private static int nextId = 1;

    static {
        budgetLimits.put("Food", 250.0);
        budgetLimits.put("Transport", 120.0);
        budgetLimits.put("Shopping", 150.0);
        budgetLimits.put("Bills", 130.0);

        add(Transaction.INCOME, "Salary", 850, "2026-11-01", "Monthly Salary");
        add(Transaction.EXPENSE, "Food", 110, "2026-11-02", "Grocery Store");
        add(Transaction.EXPENSE, "Food", 70, "2026-11-03", "Restaurant");
        add(Transaction.EXPENSE, "Transport", 60, "2026-11-02", "Fuel");
        add(Transaction.EXPENSE, "Transport", 35, "2026-11-04", "Taxi");
        add(Transaction.EXPENSE, "Shopping", 120, "2026-11-05", "Clothing");
        add(Transaction.EXPENSE, "Bills", 45, "2026-11-01", "Electricity Bill");
        add(Transaction.EXPENSE, "Bills", 25, "2026-11-01", "Internet Bill");
        // Older transaction, only to test the date filter
        add(Transaction.EXPENSE, "Transport", 15, "2026-10-29", "Taxi");
    }

    private TransactionRepository() { }

    // ---------- Write ----------
    public static void add(String type, String category, double amount, String date, String description) {
        data.add(new Transaction(nextId++, amount, type, category, date, description));
    }

    // ---------- Read ----------
    /** All transactions, newest first. */
    public static List<Transaction> getAll() {
        List<Transaction> copy = new ArrayList<>(data);
        Collections.sort(copy, (a, b) -> {
            int c = b.getDate().compareTo(a.getDate());
            return c != 0 ? c : b.getTransactionId() - a.getTransactionId();
        });
        return copy;
    }

    public static double totalIncome(String month) { return total(Transaction.INCOME, month); }
    public static double totalExpenses(String month) { return total(Transaction.EXPENSE, month); }

    private static double total(String type, String month) {
        double sum = 0;
        for (Transaction t : data) {
            if (t.getType().equals(type) && t.getDate().startsWith(month)) sum += t.getAmount();
        }
        return sum;
    }

    public static double spentIn(String category, String month) {
        double sum = 0;
        for (Transaction t : data) {
            if (!t.isIncome() && t.getCategory().equals(category) && t.getDate().startsWith(month)) {
                sum += t.getAmount();
            }
        }
        return sum;
    }

    public static Map<String, Double> getBudgetLimits() { return budgetLimits; }

    public static double totalBudget() {
        double sum = 0;
        for (double v : budgetLimits.values()) sum += v;
        return sum;
    }

    // ---------- Formatting helpers ----------
    public static String money(double value) {
        return String.format(Locale.US, "%.2f JOD", value);
    }

    public static String moneyShort(double value) {
        return String.format(Locale.US, "%.0f JOD", value);
    }

    public static String shortDate(String iso) { return reformat(iso, "dd MMM"); }
    public static String longDate(String iso) { return reformat(iso, "dd MMM yyyy"); }

    private static String reformat(String iso, String pattern) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso);
            return new SimpleDateFormat(pattern, Locale.US).format(d);
        } catch (ParseException e) {
            return iso;
        }
    }
}