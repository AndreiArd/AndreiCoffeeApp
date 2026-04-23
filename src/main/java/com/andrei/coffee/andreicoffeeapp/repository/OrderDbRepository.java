package com.andrei.coffee.andreicoffeeapp.repository;

import com.andrei.coffee.andreicoffeeapp.domain.Order;
import com.andrei.coffee.andreicoffeeapp.domain.OrderStatus;
import com.andrei.coffee.andreicoffeeapp.domain.dto.OrderDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderDbRepository implements Repository<Integer, Order> {

    @Override
    public Optional<Order> findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM orders WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(extractOrderFromResultSet(resultSet));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Order> findAll() throws SQLException {
        return getOrdersByQuery("SELECT * FROM orders ORDER BY order_date DESC");
    }

    /**
     * finds all orders made my a User (based on its id)
     *
     * @param userId the user ID
     * @return a list of order objects
     */
    public List<Order> findAllByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM orders WHERE id_user = ? ORDER BY order_date DESC";
        List<Order> orders = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    orders.add(extractOrderFromResultSet(resultSet));
                }
            }
        }
        return orders;
    }

    /**
     * filters orders based on their status
     *
     * @param status the OrderStatus
     * @return a list  order objects
     */
    public List<Order> findAllByStatus(OrderStatus status) throws SQLException {
        String sql = "SELECT * FROM orders WHERE status = ? ORDER BY order_date ASC";
        List<Order> orders = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    orders.add(extractOrderFromResultSet(resultSet));
                }
            }
        }
        return orders;
    }

    public List<Order> findAllPendingOrders() throws SQLException {
        return findAllByStatus(OrderStatus.PENDING);
    }

    public List<Order> findAllPreparingOrders() throws SQLException {
        return findAllByStatus(OrderStatus.PREPARING);
    }

    public List<Order> findAllCompletedOrders() throws SQLException {
        return findAllByStatus(OrderStatus.COMPLETED);
    }

    public List<Order> findAllCancelledOrders() throws SQLException {
        return findAllByStatus(OrderStatus.CANCELLED);
    }

    @Override
    public Order save(Order entity) throws SQLException {
        if (entity.getId() == null) {
            return insert(entity);
        } else {
            return update(entity);
        }
    }

    /**
     * modifies the status  of a specific order
     *
     * @param orderId the order id
     * @param status the new order status
     */
    public void updateStatus(int orderId, OrderStatus status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            statement.setInt(2, orderId);
            statement.executeUpdate();
        }
    }

    @Override
    public void delete(Integer id) throws SQLException {
        String sql = "DELETE FROM orders WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    /**
     * inserts a new order
     *
     * @param entity the order object
     * @return the saved order object
     */
    private Order insert(Order entity) throws SQLException {
        String sql = "INSERT INTO orders (id_user, additional_details, points_used, status) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, entity.getIdUser());
            statement.setString(2, entity.getAdditionalDetails());
            statement.setInt(3, entity.getPointsUsed());
            statement.setString(4, entity.getStatus().name());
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
     * updates an order
     *
     * @param entity the order object
     * @return the updated order object
     */
    private Order update(Order entity) throws SQLException {
        String sql = "UPDATE orders SET id_user = ?, additional_details = ?, points_used = ?, status = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, entity.getIdUser());
            statement.setString(2, entity.getAdditionalDetails());
            statement.setInt(3, entity.getPointsUsed());
            statement.setString(4, entity.getStatus().name());
            statement.setInt(5, entity.getId());
            statement.executeUpdate();
        }
        return entity;
    }

    /**
     * gets a Order object from a sql data row
     *
     * @param resultSet the row data
     * @return an Order
     */
    private Order extractOrderFromResultSet(ResultSet resultSet) throws SQLException {
        return new Order(
                resultSet.getInt("id"),
                resultSet.getInt("id_user"),
                resultSet.getString("additional_details"),
                resultSet.getInt("points_used"),
                resultSet.getTimestamp("order_date").toLocalDateTime(),
                OrderStatus.valueOf(resultSet.getString("status"))
        );
    }

    /**
     * gets a list of Order objects from a SQL query
     *
     * @param query the query string
     * @return a list of Order objects
     */
    private List<Order> getOrdersByQuery(String query) throws SQLException {
        List<Order> orders = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                orders.add(extractOrderFromResultSet(resultSet));
            }
        }
        return orders;
    }

    // gets orders combined with the username from the users table
    public List<OrderDTO> findAllOrdersWithUsernames() throws SQLException {
        String sql = "SELECT o.id, u.username, o.order_date, o.status, o.points_used, o.additional_details " +
                "FROM orders o JOIN users u ON o.id_user = u.id ORDER BY o.order_date DESC";

        List<OrderDTO> dtos = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                dtos.add(new OrderDTO(
                        resultSet.getInt("id"),
                        resultSet.getString("username"),
                        resultSet.getTimestamp("order_date").toLocalDateTime(),
                        OrderStatus.valueOf(resultSet.getString("status")),
                        resultSet.getInt("points_used"),
                        resultSet.getString("additional_details")
                ));
            }
        }
        return dtos;
    }
}