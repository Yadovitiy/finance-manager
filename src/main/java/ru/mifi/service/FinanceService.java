package ru.mifi.service;

import ru.mifi.model.Transaction;
import ru.mifi.model.User;
import ru.mifi.model.Wallet;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FinanceService {
    private final Map<String, Wallet> wallets = new HashMap<>();

    public FinanceService() {
        // Инициализация кошельков будет происходить при входе пользователя
    }

    public Wallet getOrCreateWallet(User user) {
        return wallets.computeIfAbsent(user.getLogin(), k -> new Wallet(user));
    }

    public void addTransaction(User user, Transaction.Type type, String category, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма должна быть больше нуля");
        }
        
        Wallet wallet = getOrCreateWallet(user);
        Transaction transaction = new Transaction(type, category, amount);
        wallet.addTransaction(transaction);

        // Проверка на оповещения (по ТЗ)
        if (type == Transaction.Type.EXPENSE) {
            checkBudgetAndNotify(wallet, category);
        }
        checkIncomeVsExpense(wallet);
    }

    public void setBudget(User user, String category, double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Бюджет не может быть отрицательным");
        }
        Wallet wallet = getOrCreateWallet(user);
        wallet.setBudget(category, amount);
    }

    // Расчет общих доходов
    public double getTotalIncome(User user) {
        return getTransactionsByType(user, Transaction.Type.INCOME).stream()
                .mapToDouble(Transaction::getAmount).sum();
    }

    // Расчет общих расходов
    public double getTotalExpense(User user) {
        return getTransactionsByType(user, Transaction.Type.EXPENSE).stream()
                .mapToDouble(Transaction::getAmount).sum();
    }

    // Получение транзакций по типу
    private List<Transaction> getTransactionsByType(User user, Transaction.Type type) {
        return getOrCreateWallet(user).getTransactions().stream()
                .filter(t -> t.getType() == type)
                .toList();
    }

    // Статистика по категориям расходов
    public Map<String, Double> getExpensesByCategory(User user) {
        Map<String, Double> result = new HashMap<>();
        for (Transaction t : getTransactionsByType(user, Transaction.Type.EXPENSE)) {
            result.merge(t.getCategory(), t.getAmount(), Double::sum);
        }
        return result;
    }

    // Расчет остатка бюджета (budget - expenses)
    public Map<String, Double> getRemainingBudgets(User user) {
        Wallet wallet = getOrCreateWallet(user);
        Map<String, Double> expenses = getExpensesByCategory(user);
        Map<String, Double> remaining = new HashMap<>();

        for (Map.Entry<String, Double> budgetEntry : wallet.getBudgets().entrySet()) {
            String category = budgetEntry.getKey();
            double budget = budgetEntry.getValue();
            double spent = expenses.getOrDefault(category, 0.0);
            remaining.put(category, budget - spent);
        }
        return remaining;
    }

    // Оповещение о превышении бюджета (и 80% лимита)
    private void checkBudgetAndNotify(Wallet wallet, String category) {
        Double budget = wallet.getBudgets().get(category);
        if (budget == null) return;

        double spent = wallet.getTransactions().stream()
                .filter(t -> t.getType() == Transaction.Type.EXPENSE && t.getCategory().equals(category))
                .mapToDouble(Transaction::getAmount).sum();

        if (spent > budget) {
            System.out.printf("⚠️ ВНИМАНИЕ: Вы превысили бюджет по категории '%s' на %.2f!%n", category, spent - budget);
        } else if (spent >= budget * 0.8) {
            System.out.printf("⚠️ ПРЕДУПРЕЖДЕНИЕ: Вы израсходовали %.0f%% бюджета по категории '%s'%n", (spent/budget)*100, category);
        }
    }

    // Оповещение о превышении расходов над доходами
    private void checkIncomeVsExpense(Wallet wallet) {
        double income = wallet.getTransactions().stream().filter(t -> t.getType() == Transaction.Type.INCOME).mapToDouble(Transaction::getAmount).sum();
        double expense = wallet.getTransactions().stream().filter(t -> t.getType() == Transaction.Type.EXPENSE).mapToDouble(Transaction::getAmount).sum();
        
        if (expense > income) {
            System.out.println("⚠️ ВНИМАНИЕ: Ваши общие расходы превышают доходы!");
        }
    }
}