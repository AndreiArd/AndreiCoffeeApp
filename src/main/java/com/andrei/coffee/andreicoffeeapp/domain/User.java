package com.andrei.coffee.andreicoffeeapp.domain;

import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;

import java.time.LocalDateTime;

/**
 * represents an app user
 */
public class User implements Entity<Integer> {
    private Integer id;
    private String username;
    private String password;
    private UserRole role;
    private int highscore;
    private int loyaltyPointsBalance;
    private LocalDateTime createdDate;

    /**
     * creates a new user and checks if username, password and role are ok
     */
    public User(String username, String password, UserRole role) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new ValidationException("username and password cannot be null or empty");
        }
        if (role == null) {
            throw new ValidationException("user role must be defined");
        }
        this.username = username;
        this.password = password;
        this.role = role;
        this.highscore = 0;
        this.loyaltyPointsBalance = 0;
    }

    /**
     * loads a user from database and checks if points are valid
     */
    public User(Integer id, String username, String password, UserRole role, int highscore, int loyaltyPointsBalance, LocalDateTime createdDate) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new ValidationException("username and password cannot be null or empty");
        }
        if (role == null) {
            throw new ValidationException("user role must be defined");
        }
        if (highscore < 0 || loyaltyPointsBalance < 0) {
            throw new ValidationException("highscore and loyalty points cannot be negative");
        }
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.highscore = highscore;
        this.loyaltyPointsBalance = loyaltyPointsBalance;
        this.createdDate = createdDate;
    }

    @Override
    public Integer getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public UserRole getRole() { return role; }
    public int getHighscore() { return highscore; }
    public int getLoyaltyPointsBalance() { return loyaltyPointsBalance; }
    public LocalDateTime getCreatedDate() { return createdDate; }

    @Override
    public void setId(Integer id) { this.id = id; }
    public void setPassword(String password) { this.password = password; }
    public void setHighscore(int highscore) { this.highscore = highscore; }
    public void setLoyaltyPointsBalance(int loyaltyPointsBalance) { this.loyaltyPointsBalance = loyaltyPointsBalance; }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' +
                ", points=" + loyaltyPointsBalance +
                '}';
    }
}