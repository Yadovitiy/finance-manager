package ru.mifi;

import ru.mifi.repository.InMemoryUserRepository;
import ru.mifi.repository.UserRepository;
import ru.mifi.service.AuthService;
import ru.mifi.service.FinanceService;
import ru.mifi.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        // Инициализация хранилища
        UserRepository userRepository = new InMemoryUserRepository();

        // Инициализация сервисов
        AuthService authService = new AuthService(userRepository);
        FinanceService financeService = new FinanceService();

        // Запуск UI
        ConsoleUI ui = new ConsoleUI(authService, financeService);
        ui.start();
    }
}