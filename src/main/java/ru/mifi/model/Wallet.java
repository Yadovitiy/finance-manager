package ru.mifi.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Wallet {
    private final User owner;
    private final List<Transaction> transactions;
    private final Map<String, Double> budgets; // Бюджеты по категориям

    public Wallet(User owner) {
        this.owner = owner;
        this.transactions = new ArrayList<>();
        this.budgets = new HashMap<>();
    }

    public User getOwner() { return owner; }
    public List<Transaction> getTransactions() { return transactions; }
    public Map<String, Double> getBudgets() { return budgets; }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public void setBudget(String category, double amount) {
        budgets.put(category, amount);
    }
}