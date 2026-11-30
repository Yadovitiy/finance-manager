package ru.mifi.model;

import java.time.LocalDateTime;

public class Transaction {
    public enum Type { INCOME, EXPENSE }

    private final Type type;
    private final String category;
    private final double amount;
    private final LocalDateTime date;

    public Transaction(Type type, String category, double amount) {
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.date = LocalDateTime.now();
    }

    public Type getType() { return type; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public LocalDateTime getDate() { return date; }

    @Override
    public String toString() {
        return String.format("[%s] %s: %.2f (%s)", date.toLocalDate(), category, amount, type);
    }
}