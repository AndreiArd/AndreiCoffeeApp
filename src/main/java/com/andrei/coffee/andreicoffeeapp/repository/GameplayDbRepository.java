package com.andrei.coffee.andreicoffeeapp.repository;

import com.andrei.coffee.andreicoffeeapp.domain.Gameplay;
import com.andrei.coffee.andreicoffeeapp.domain.dto.GameplayDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GameplayDbRepository implements Repository<Integer, Gameplay> {

    @Override
    public Optional<Gameplay> findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM gameplays WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(extractGameplayFromResultSet(resultSet));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Gameplay> findAll() throws SQLException {
        return getGameplaysByQuery("SELECT * FROM gameplays ORDER BY points_earned DESC, game_date DESC");
    }

    /**
     * gets all games linked to a user ID
     *
     * @param userId the user id
     * @return a list of gameplay objects
     */
    public List<Gameplay> findAllByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM gameplays WHERE id_user = ? ORDER BY game_date DESC";
        List<Gameplay> gameplays = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    gameplays.add(extractGameplayFromResultSet(resultSet));
                }
            }
        }
        return gameplays;
    }

    @Override
    public Gameplay save(Gameplay entity) throws SQLException {
        if (entity.getId() == null) {
            return insert(entity);
        } else {
            return update(entity);
        }
    }

    @Override
    public void delete(Integer id) throws SQLException {
        String sql = "DELETE FROM gameplays WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    /**
     * inserts a new gameplay into the database
     *
     * @param entity the gameplay object
     * @return the saved gameplay object
     */
    private Gameplay insert(Gameplay entity) throws SQLException {
        String sql = "INSERT INTO gameplays (game, points_earned, id_user) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, entity.getGame());
            statement.setInt(2, entity.getPointsEarned());
            statement.setInt(3, entity.getIdUser());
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
     * updates an existing gameplay
     *
     * @param entity the gameplay object
     * @return the updated gameplay object
     */
    private Gameplay update(Gameplay entity) throws SQLException {
        String sql = "UPDATE gameplays SET game = ?, points_earned = ?, id_user = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, entity.getGame());
            statement.setInt(2, entity.getPointsEarned());
            statement.setInt(3, entity.getIdUser());
            statement.setInt(4, entity.getId());
            statement.executeUpdate();
        }
        return entity;
    }

    /**
     * gets a Gameplay object from a sql data row
     *
     * @param resultSet the row data
     * @return a Gameplay object
     */
    private Gameplay extractGameplayFromResultSet(ResultSet resultSet) throws SQLException {
        return new Gameplay(
                resultSet.getInt("id"),
                resultSet.getString("game"),
                resultSet.getInt("points_earned"),
                resultSet.getInt("id_user"),
                resultSet.getTimestamp("game_date").toLocalDateTime()
        );
    }

    /**
     * gets a list of Gameplay objects from a SQL query
     *
     * @param query the query string
     * @return a list of Gameplay objects
     */
    private List<Gameplay> getGameplaysByQuery(String query) throws SQLException {
        List<Gameplay> gameplays = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                gameplays.add(extractGameplayFromResultSet(resultSet));
            }
        }
        return gameplays;
    }


    // gets gameplays with the username joined from the users table
    public List<GameplayDTO> findAllWithUsernames() throws SQLException {
        String query = "SELECT g.id, u.username, g.game, g.points_earned " +
                "FROM gameplays g " +
                "JOIN users u ON g.id_user = u.id " +
                "ORDER BY g.id DESC";

        List<GameplayDTO> dtos = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                dtos.add(new GameplayDTO(
                        resultSet.getInt("id"),
                        resultSet.getString("username"),
                        resultSet.getString("game"),
                        resultSet.getInt("points_earned")
                ));
            }
        }
        return dtos;
    }
}