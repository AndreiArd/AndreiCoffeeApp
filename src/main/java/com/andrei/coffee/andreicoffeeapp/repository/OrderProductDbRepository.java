package com.andrei.coffee.andreicoffeeapp.repository;

import com.andrei.coffee.andreicoffeeapp.domain.OrderProduct;
import com.andrei.coffee.andreicoffeeapp.domain.dto.OrderProductDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderProductDbRepository implements Repository<Integer, OrderProduct> {

    @Override
    public Optional<OrderProduct> findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM order_products WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(extractOrderProductFromResultSet(resultSet));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<OrderProduct> findAll() throws SQLException {
        return getOrderProductsByQuery("SELECT * FROM order_products ORDER BY id ASC");
    }

    /**
     *
     * finds all the associations for an id of an order
     *
     * @param orderId the order id
     * @return a list of orderproduct objects
     */
    public List<OrderProduct> findByOrderId(int orderId) throws SQLException {
        String sql = "SELECT * FROM order_products WHERE id_order = ?";
        List<OrderProduct> orderProducts = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    orderProducts.add(extractOrderProductFromResultSet(resultSet));
                }
            }
        }
        return orderProducts;
    }

    /**
     * removes all product associations linked to an order
     *
     * @param orderId the order id
     */
    public void deleteByOrderId(int orderId) throws SQLException {
        String sql = "DELETE FROM order_products WHERE id_order = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            statement.executeUpdate();
        }
    }

    @Override
    public OrderProduct save(OrderProduct entity) throws SQLException {
        if (entity.getId() == null) {
            return insert(entity);
        } else {
            return update(entity);
        }
    }

    @Override
    public void delete(Integer id) throws SQLException {
        String sql = "DELETE FROM order_products WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    /**
     * inserts a new association between a product and an order
     *
     * @param entity the object to store
     * @return the stored object
     */
    private OrderProduct insert(OrderProduct entity) throws SQLException {
        String sql = "INSERT INTO order_products (id_order, id_product, quantity, purchase_price) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, entity.getIdOrder());
            statement.setInt(2, entity.getIdProduct());
            statement.setInt(3, entity.getQuantity());
            statement.setBigDecimal(4, entity.getPurchasePrice());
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
     * updates an existing association betweena product and a order
     *
     * @param entity the object to update
     * @return the updated object
     */
    private OrderProduct update(OrderProduct entity) throws SQLException {
        String sql = "UPDATE order_products SET id_order = ?, id_product = ?, quantity = ?, purchase_price = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, entity.getIdOrder());
            statement.setInt(2, entity.getIdProduct());
            statement.setInt(3, entity.getQuantity());
            statement.setBigDecimal(4, entity.getPurchasePrice());
            statement.setInt(5, entity.getId());
            statement.executeUpdate();
        }
        return entity;
    }

    /**
     * gets a OrderProduct object from a sql data row
     *
     * @param resultSet the row data
     * @return an orderproduct
     */
    private OrderProduct extractOrderProductFromResultSet(ResultSet resultSet) throws SQLException {
        return new OrderProduct(
                resultSet.getInt("id"),
                resultSet.getInt("id_order"),
                resultSet.getInt("id_product"),
                resultSet.getInt("quantity"),
                resultSet.getBigDecimal("purchase_price")
        );
    }

    /**
     * gets a list of OrderProduct objects from a SQL query
     *
     * @param query the query string
     * @return a list of OrderProduct objects
     */
    private List<OrderProduct> getOrderProductsByQuery(String query) throws SQLException {
        List<OrderProduct> orderProducts = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                orderProducts.add(extractOrderProductFromResultSet(resultSet));
            }
        }
        return orderProducts;
    }

    // gets the products for a specific order with their actual names
    public List<OrderProductDTO> findProductsForOrder(int orderId) throws SQLException {
        String sql = "SELECT p.name, op.quantity, op.purchase_price " +
                "FROM order_products op JOIN products p ON op.id_product = p.id " +
                "WHERE op.id_order = ?";

        List<OrderProductDTO> dtos = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    dtos.add(new OrderProductDTO(
                            resultSet.getString("name"),
                            resultSet.getInt("quantity"),
                            resultSet.getBigDecimal("purchase_price")
                    ));
                }
            }
        }
        return dtos;
    }
}