package com.andrei.coffee.andreicoffeeapp.service;

import com.andrei.coffee.andreicoffeeapp.domain.User;
import com.andrei.coffee.andreicoffeeapp.domain.UserRole;
import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;
import com.andrei.coffee.andreicoffeeapp.repository.UserDbRepository;
import com.andrei.coffee.andreicoffeeapp.utils.SecurityUtils;

import java.sql.SQLException;
import java.util.Optional;

public class UserService {

    private final UserDbRepository userRepository;

    public UserService(UserDbRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * authenticates a user
     *
     * @param username user credentials
     * @param password user credentials
     * @return authenticated user object
     * @throws ValidationException if credentials are missing or invalid
     */
    public User login(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("username cannot be empty");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("password cannot be empty");
        }

        Optional<User> optionalUser = userRepository.findByUsername(username.trim());

        if (optionalUser.isEmpty()) {
            throw new ValidationException("incorrect username");
        }

        User user = optionalUser.get();
        String hashedInputPassword = SecurityUtils.hashPassword(password);

        if (!user.getPassword().equals(hashedInputPassword)) {
            throw new ValidationException("incorrect password");
        }

        return user;
    }

    /**
     * registers a new user
     *
     * @param username new username
     * @param password new password
     * @param role assigned role
     * @return saved user object
     * @throws ValidationException if input is invalid or username exists
     */
    public User registerNewUser(String username, String password, UserRole role) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("username cannot be empty");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("password cannot be empty");
        }

        if (password.length() < 6) {
            throw new ValidationException("password must have at least 6 characters");
        }

        if (userRepository.existsByUsername(username.trim())) {
            throw new ValidationException("username is already taken");
        }

        String hashedPassword = SecurityUtils.hashPassword(password);
        User newUser = new User(username.trim(), hashedPassword, role);

        return userRepository.save(newUser);
    }

    /**
     * updates an existing user in the database
     *
     * @param user the user object with updated data
     * @return the updated user object
     */
    public User updateUser(User user) throws SQLException {
        return userRepository.save(user);
    }

    // updates the user's game scores safely
    public void updateUserScores(int userId, int newHighscore, int newLoyaltyPoints) throws SQLException {
        userRepository.updateScores(userId, newHighscore, newLoyaltyPoints);
    }

}