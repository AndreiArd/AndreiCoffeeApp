package com.andrei.coffee.andreicoffeeapp.repository;

import com.andrei.coffee.andreicoffeeapp.domain.Review;
import com.andrei.coffee.andreicoffeeapp.domain.dto.ReviewDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReviewDbRepository implements Repository<Integer, Review> {

    @Override
    public Optional<Review> findById(Integer id) throws SQLException {
        String query = "SELECT * FROM reviews WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(extractReviewFromResultSet(resultSet));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Review> findAll() throws SQLException {
        return getReviewsByQuery("SELECT * FROM reviews ORDER BY id DESC");
    }

    /**
     * gets reviews submitted by a specific user
     *
     * @param userId the ID of the User
     * @return a list of reviews
     */
    public List<Review> findAllByUserId(int userId) throws SQLException {
        String query = "SELECT * FROM reviews WHERE id_user = ? ORDER BY id DESC";
        List<Review> reviews = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    reviews.add(extractReviewFromResultSet(resultSet));
                }
            }
        }
        return reviews;
    }

    /**
     * gets reviews sorted descending by rating and id
     *
     * @return a sorted list of reviews
     */
    public List<Review> findAllSortedByStarsDesc() throws SQLException {
        return getReviewsByQuery("SELECT * FROM reviews ORDER BY stars DESC, id DESC");
    }

    @Override
    public Review save(Review entity) throws SQLException {
        if (entity.getId() == null) {
            return insert(entity);
        } else {
            return update(entity);
        }
    }

    @Override
    public void delete(Integer id) throws SQLException {
        String query = "DELETE FROM reviews WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    /**
     * inserts a new review
     *
     * @param entity the review object
     * @return the saved review object
     */
    private Review insert(Review entity) throws SQLException {
        String query = "INSERT INTO reviews (id_user, stars, message) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, entity.getIdUser());
            statement.setInt(2, entity.getStars());
            statement.setString(3, entity.getMessage());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getInt(1));
                }
            }
        }
        return entity;
    }

    /**
     * updates an existing review
     *
     * @param entity the review object
     * @return the updated review object
     */
    private Review update(Review entity) throws SQLException {
        String query = "UPDATE reviews SET id_user = ?, stars = ?, message = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, entity.getIdUser());
            statement.setInt(2, entity.getStars());
            statement.setString(3, entity.getMessage());
            statement.setInt(4, entity.getId());
            statement.executeUpdate();
        }
        return entity;
    }

    /**
     * gets a review object from a sql data row
     *
     * @param resultSet the row data
     * @return a review object
     */
    private Review extractReviewFromResultSet(ResultSet resultSet) throws SQLException {
        return new Review(
                resultSet.getInt("id"),
                resultSet.getInt("id_user"),
                resultSet.getInt("stars"),
                resultSet.getString("message")
        );
    }

    /**
     * gets a list of Review objects from a SQL query
     *
     * @param query the query string
     * @return a list of Review objects
     */
    private List<Review> getReviewsByQuery(String query) throws SQLException {
        List<Review> reviews = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                reviews.add(extractReviewFromResultSet(resultSet));
            }
        }
        return reviews;
    }

    // gets reviews with the username joined from the users table
    public List<ReviewDTO> findAllWithUsernames() throws SQLException {
        String query = "SELECT r.id, u.username, r.stars, r.message " +
                "FROM reviews r " +
                "JOIN users u ON r.id_user = u.id " +
                "ORDER BY r.id DESC";

        List<ReviewDTO> dtos = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                dtos.add(new ReviewDTO(
                        resultSet.getInt("id"),
                        resultSet.getString("username"),
                        resultSet.getInt("stars"),
                        resultSet.getString("message")
                ));
            }
        }
        return dtos;
    }
}