package com.andrei.coffee.andreicoffeeapp.repository;

import com.andrei.coffee.andreicoffeeapp.domain.ActivityLog;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ActivityLogDbRepository implements Repository<Integer, ActivityLog> {

    @Override
    public Optional<ActivityLog> findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM activity_log WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(extractLogFromResultSet(resultSet));
                }
            }
        }
        return Optional.empty();
    }

    // gets all new logs after a specific id to avoid loading old data
    public List<ActivityLog> findAllAfterId(int lastId) throws SQLException {
        String sql = "SELECT * FROM activity_log WHERE id > ? ORDER BY id ASC";
        List<ActivityLog> logs = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, lastId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    logs.add(extractLogFromResultSet(resultSet));
                }
            }
        }
        return logs;
    }

    @Override
    public List<ActivityLog> findAll() throws SQLException {
        return new ArrayList<>();
    }

    // saves a new activity log
    @Override
    public ActivityLog save(ActivityLog entity) throws SQLException {
        String sql = "INSERT INTO activity_log (event_type, message, entity_id) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, entity.getEventType());
            statement.setString(2, entity.getMessage());
            statement.setInt(3, entity.getEntityId());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getInt(1));
                }
            }
        }
        return entity;
    }

    @Override
    public void delete(Integer id) throws SQLException {}

    // helper method to read data from the database row
    private ActivityLog extractLogFromResultSet(ResultSet rs) throws SQLException {
        return new ActivityLog(
                rs.getInt("id"),
                rs.getString("event_type"),
                rs.getString("message"),
                rs.getInt("entity_id"),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}