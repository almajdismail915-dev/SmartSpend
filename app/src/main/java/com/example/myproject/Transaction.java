package com.example.myproject;

public class Transaction {
    public static final String INCOME = "INCOME";
    public static final String EXPENSE = "EXPENSE";

    private final int transactionId;
    private final double amount;
    private final String type;        // INCOME or EXPENSE
    private final String category;
    private final String date;        // ISO format: yyyy-MM-dd
    private final String description;

    public Transaction(int transactionId, double amount, String type,
                       String category, String date, String description) {
        this.transactionId = transactionId;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.date = date;
        this.description = description;
    }

    public int getTransactionId() { return transactionId; }
    public double getAmount() { return amount; }
    public String getType() { return type; }
    public String getCategory() { return category; }
    public String getDate() { return date; }
    public String getDescription() { return description; }
    public boolean isIncome() { return INCOME.equals(type); }
}