package ru.mifi.service;

import ru.mifi.model.User;
import ru.mifi.repository.UserRepository;

import java.util.Optional;

public class AuthService {
    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void register(String login, String password) {
        if (userRepository.findByLogin(login).isPresent()) {
            throw new IllegalArgumentException("Пользователь с таким логином уже существует");
        }
        User newUser = new User(login, password);
        userRepository.saveUser(newUser);
        System.out.println("Пользователь " + login + " успешно зарегистрирован.");
    }

    public User login(String login, String password) {
        Optional<User> userOpt = userRepository.findByLogin(login);
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Пользователь не найден");
        }
        User user = userOpt.get();
        if (!user.checkPassword(password)) {
            throw new SecurityException("Неверный пароль");
        }
        return user;
    }
}