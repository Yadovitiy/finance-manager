package ru.mifi.ui;

import java.util.Map;
import java.util.Scanner;

import ru.mifi.model.Transaction;
import ru.mifi.model.User;
import ru.mifi.service.AuthService;
import ru.mifi.service.FinanceService;

public class ConsoleUI {
    private final AuthService authService;
    private final FinanceService financeService;
    private final Scanner scanner;
    private User currentUser;

    public ConsoleUI(AuthService authService, FinanceService financeService) {
        this.authService = authService;
        this.financeService = financeService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("=== Добро пожаловать в Систему Управления Финансами ===");

        while (true) {
            System.out.println("\n1. Войти\n2. Зарегистрироваться\n0. Выход");
            System.out.print("Выберите действие: ");
            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                if (login())
                    break;
            } else if (choice.equals("2")) {
                register();
            } else if (choice.equals("0")) {
                System.out.println("До свидания!");
                return;
            } else {
                System.out.println("Неверная команда.");
            }
        }

        // Главное меню (после успешного входа)
        boolean running = true;
        while (running) {
            printMenu();
            String command = scanner.nextLine().trim().toLowerCase();

            switch (command) {
                case "1":
                    addTransaction(Transaction.Type.INCOME);
                    break;
                case "2":
                    addTransaction(Transaction.Type.EXPENSE);
                    break;
                case "3":
                    setBudget();
                    break;
                case "4":
                    showStatistics();
                    break;
                case "0":
                    running = false;
                    System.out.println("Выход из аккаунта.");
                    break;
                default:
                    System.out.println("Неизвестная команда.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n--- Главное меню ---");
        System.out.println("1. Добавить доход");
        System.out.println("2. Добавить расход");
        System.out.println("3. Установить бюджет на категорию");
        System.out.println("4. Показать статистику");
        System.out.println("0. Выйти из аккаунта");
        System.out.print("Выберите действие: ");
    }

    private boolean login() {
        System.out.print("Логин: ");
        String login = scanner.nextLine().trim();
        System.out.print("Пароль: ");
        String password = scanner.nextLine().trim();

        try {
            currentUser = authService.login(login, password);
            System.out.println("Успешный вход. Привет, " + currentUser.getLogin() + "!");
            return true;
        } catch (Exception e) {
            System.out.println("Ошибка входа: " + e.getMessage());
            return false;
        }
    }

    private void register() {
        System.out.print("Придумайте логин: ");
        String login = scanner.nextLine().trim();
        System.out.print("Придумайте пароль: ");
        String password = scanner.nextLine().trim();

        try {
            authService.register(login, password);
        } catch (Exception e) {
            System.out.println("Ошибка регистрации: " + e.getMessage());
        }
    }

    private void addTransaction(Transaction.Type type) {
        System.out.print("Введите категорию: ");
        String category = scanner.nextLine().trim();

        System.out.print("Введите сумму: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine().trim());
            financeService.addTransaction(currentUser, type, category, amount);
            System.out.println("Операция успешно добавлена.");
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: сумма должна быть числом.");
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void setBudget() {
        System.out.print("Введите категорию для бюджета: ");
        String category = scanner.nextLine().trim();

        System.out.print("Введите сумму бюджета: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine().trim());
            financeService.setBudget(currentUser, category, amount);
            System.out.println("Бюджет установлен.");
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: сумма должна быть числом.");
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void showStatistics() {
        System.out.println("\n=== Ваша Финансовая Статистика ===");

        double totalIncome = financeService.getTotalIncome(currentUser);
        double totalExpense = financeService.getTotalExpense(currentUser);

        System.out.printf("Общий доход: %.2f%n", totalIncome);
        System.out.printf("Общие расходы: %.2f%n", totalExpense);

        System.out.println("\nРасходы по категориям:");
        Map<String, Double> expenses = financeService.getExpensesByCategory(currentUser);
        if (expenses.isEmpty()) {
            System.out.println("  (Нет расходов)");
        } else {
            expenses.forEach((cat, sum) -> System.out.printf("  %s: %.2f%n", cat, sum));
        }

        System.out.println("\nБюджеты по категориям:");
        Map<String, Double> remaining = financeService.getRemainingBudgets(currentUser);
        if (remaining.isEmpty()) {
            System.out.println("  (Бюджеты не установлены)");
        } else {
            remaining.forEach((cat, rem) -> {
                double budget = financeService.getOrCreateWallet(currentUser).getBudgets().get(cat);
                System.out.printf("  %s: Бюджет %.2f, Остаток: %.2f%n", cat, budget, rem);
            });
        }
    }
}