package ru.mifi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.mifi.model.Transaction;
import ru.mifi.model.User;
import ru.mifi.repository.InMemoryUserRepository;
import ru.mifi.service.AuthService;
import ru.mifi.service.FinanceService;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class FinanceServiceTest {
    private FinanceService financeService;
    private User testUser;

    @BeforeEach
    void setUp() {
        financeService = new FinanceService();
        testUser = new User("testUser", "password");
    }

    @Test
    void testAddIncomeAndExpense() {
        financeService.addTransaction(testUser, Transaction.Type.INCOME, "Зарплата", 50000);
        financeService.addTransaction(testUser, Transaction.Type.EXPENSE, "Еда", 1500);

        assertEquals(50000, financeService.getTotalIncome(testUser));
        assertEquals(1500, financeService.getTotalExpense(testUser));
    }

    @Test
    void testExpensesByCategory() {
        financeService.addTransaction(testUser, Transaction.Type.EXPENSE, "Еда", 500);
        financeService.addTransaction(testUser, Transaction.Type.EXPENSE, "Еда", 300);
        financeService.addTransaction(testUser, Transaction.Type.EXPENSE, "Такси", 1000);

        Map<String, Double> expenses = financeService.getExpensesByCategory(testUser);
        
        assertEquals(800, expenses.get("Еда"));
        assertEquals(1000, expenses.get("Такси"));
    }

    @Test
    void testBudgetCalculation() {
        financeService.setBudget(testUser, "Еда", 4000);
        financeService.addTransaction(testUser, Transaction.Type.EXPENSE, "Еда", 300);
        financeService.addTransaction(testUser, Transaction.Type.EXPENSE, "Еда", 500);

        Map<String, Double> remaining = financeService.getRemainingBudgets(testUser);
        
        // Бюджет 4000, потрачено 800, остаток 3200
        assertEquals(3200, remaining.get("Еда"));
    }

    @Test
    void testNegativeAmountThrowsException() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            financeService.addTransaction(testUser, Transaction.Type.EXPENSE, "Еда", -100);
        });
        assertTrue(exception.getMessage().contains("больше нуля"));
    }
}