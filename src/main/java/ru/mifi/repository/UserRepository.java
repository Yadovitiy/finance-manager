package ru.mifi.repository;

import ru.mifi.model.User;
import java.util.Optional;

public interface UserRepository {
    void saveUser(User user);
    Optional<User> findByLogin(String login);
}