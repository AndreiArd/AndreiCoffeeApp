package com.andrei.coffee.andreicoffeeapp.repository;

import com.andrei.coffee.andreicoffeeapp.domain.User;
import com.andrei.coffee.andreicoffeeapp.domain.UserRole;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDbRepository implements Repository<Integer, User> {

    @Override
    public Optional<User> findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(extractUserFromResultSet(resultSet));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<User> findAll() throws SQLException {
        return getUsersByQuery("SELECT * FROM users ORDER BY id ASC");
    }

    /**
     * gets a List of all Users that have the admin role
     *
     * @return a list of users
     */
    public List<User> findAllAdmins() throws SQLException {
        return getUsersByQuery("SELECT * FROM users WHERE role = 'admin' ORDER BY id ASC");
    }

    /**
     * gets all users that have the client role
     *
     * @return a list of users
     */
    public List<User> findAllClients() throws SQLException {
        return getUsersByQuery("SELECT * FROM users WHERE role = 'client' ORDER BY id ASC");
    }

    /**
     * checks if a username exists
     *
     * @param username the target username
     * @return true if it exists, false otherwise
     */
    public boolean existsByUsername(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    /**
     * gets a User based on its username
     *
     * @param username the target username
     * @return an optional containing the user or empty if not
     */
    public Optional<User> findByUsername(String username) throws SQLException {
        String query = "SELECT * FROM users WHERE username = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(extractUserFromResultSet(resultSet));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public void delete(Integer id) throws SQLException {
        String query = "DELETE FROM users WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    /**
     * gets  the maximum highscore from the database
     *
     * @return the max value
     */
    public int getMaxHighscore() throws SQLException {
        String query = "SELECT MAX(highscore) FROM users";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public User save(User entity) throws SQLException {
        if (entity.getId() == null) {
            return insert(entity);
        } else {
            return update(entity);
        }
    }

    /**
     * updates an existing user
     *
     * @param entity the user object
     * @return the updated user
     */
    private User update(User entity) throws SQLException {
        String query = "UPDATE users SET username = ?, password = ?, role = ?, highscore = ?, loyalty_points_balance = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, entity.getUsername());
            statement.setString(2, entity.getPassword());
            statement.setString(3, entity.getRole().name());
            statement.setInt(4, entity.getHighscore());
            statement.setInt(5, entity.getLoyaltyPointsBalance());
            statement.setInt(6, entity.getId());
            statement.executeUpdate();
        }
        return entity;
    }

    /**
     * inserts a new user
     *
     * @param entity the user object
     * @return the saved user
     */
    private User insert(User entity) throws SQLException {
        String query = "INSERT INTO users (username, password, role, highscore, loyalty_points_balance) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, entity.getUsername());
            statement.setString(2, entity.getPassword());
            statement.setString(3, entity.getRole().name());
            statement.setInt(4, entity.getHighscore());
            statement.setInt(5, entity.getLoyaltyPointsBalance());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    entity.setId(generatedId);
                    return findById(generatedId).orElse(entity);
                }
            }
        }
        return entity;
    }

    /**
     * gets a User object from a sql data row
     *
     * @param resultSet the row data
     * @return a User object
     */
    private User extractUserFromResultSet(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getInt("id"),
                resultSet.getString("username"),
                resultSet.getString("password"),
                UserRole.valueOf(resultSet.getString("role").toUpperCase()),
                resultSet.getInt("highscore"),
                resultSet.getInt("loyalty_points_balance"),
                resultSet.getTimestamp("created_date").toLocalDateTime()
        );
    }

    /**
     * gets a list of User objects from a SQL query
     *
     * @param query the query string
     * @return a list of User objects
     */
    private List<User> getUsersByQuery(String query) throws SQLException {
        List<User> users = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                users.add(extractUserFromResultSet(resultSet));
            }
        }
        return users;
    }

    // updates only the highscore and loyalty points for a specific user
    public void updateScores(int userId, int newHighscore, int newLoyaltyPoints) throws SQLException {
        String query = "UPDATE users SET highscore = ?, loyalty_points_balance = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, newHighscore);
            statement.setInt(2, newLoyaltyPoints);
            statement.setInt(3, userId);
            statement.executeUpdate();
        }
    }
}