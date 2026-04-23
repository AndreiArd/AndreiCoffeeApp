package com.andrei.coffee.andreicoffeeapp.repository;

import com.andrei.coffee.andreicoffeeapp.domain.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductDbRepository implements Repository<Integer, Product> {

    @Override
    public Optional<Product> findById(Integer id) throws SQLException {
        String query = "SELECT * FROM products WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(extractProductFromResultSet(resultSet));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Product> findAll() throws SQLException {
        return getProductsByQuery("SELECT * FROM products ORDER BY id ASC");
    }

    /**
     * gets all the products that are associated with a category based on the ID of the Category
     *
     * @param categoryId the category ID
     * @return a list of products
     */
    public List<Product> findByCategory(int categoryId) throws SQLException {
        String query = "SELECT * FROM products WHERE id_category = ? ORDER BY name ASC";
        List<Product> products = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, categoryId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    products.add(extractProductFromResultSet(resultSet));
                }
            }
        }
        return products;
    }

    @Override
    public Product save(Product entity) throws SQLException {
        if (entity.getId() == null) {
            return insert(entity);
        } else {
            return update(entity);
        }
    }

    @Override
    public void delete(Integer id) throws SQLException {
        String query = "DELETE FROM products WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    /**
     * decreases the available stock of a product
     *
     * @param productId the product ID
     * @param quantity the amount to decrease
     */
    public void decrementStock(int productId, int quantity) throws SQLException {
        String query = "UPDATE products SET stock = stock - ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, quantity);
            statement.setInt(2, productId);
            statement.executeUpdate();
        }
    }

    /**
     * increases the available stock of a product
     *
     * @param productId the product ID
     * @param quantity the amount to increase
     */
    public void incrementStock(int productId, int quantity) throws SQLException {
        String query = "UPDATE products SET stock = stock + ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, quantity);
            statement.setInt(2, productId);
            statement.executeUpdate();
        }
    }

    /**
     *  checks  if a product name exists in the database
     *
     * @param name the product name
     * @return true if it exists, false otherwise
     */
    public boolean existsByName(String name) throws SQLException {
        String query = "SELECT COUNT(*) FROM products WHERE name = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, name);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    /**
     * inserts a new product
     *
     * @param entity the product object
     * @return the saved product
     */
    private Product insert(Product entity) throws SQLException {
        String query = "INSERT INTO products (id_category, name, description, price, calories, quantity, measure_unit, stock, image_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, entity.getIdCategory());
            statement.setString(2, entity.getName());
            statement.setString(3, entity.getDescription());
            statement.setBigDecimal(4, entity.getPrice());
            statement.setInt(5, entity.getCalories());
            statement.setInt(6, entity.getQuantity());
            statement.setString(7, entity.getMeasureUnit());
            statement.setInt(8, entity.getStock());
            statement.setString(9, entity.getImageUrl());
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
     * updates an existing product
     *
     * @param entity the product object
     * @return the updated product
     */
    private Product update(Product entity) throws SQLException {
        String query = "UPDATE products SET id_category = ?, name = ?, description = ?, price = ?, calories = ?, quantity = ?, measure_unit = ?, stock = ?, image_url = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, entity.getIdCategory());
            statement.setString(2, entity.getName());
            statement.setString(3, entity.getDescription());
            statement.setBigDecimal(4, entity.getPrice());
            statement.setInt(5, entity.getCalories());
            statement.setInt(6, entity.getQuantity());
            statement.setString(7, entity.getMeasureUnit());
            statement.setInt(8, entity.getStock());
            statement.setString(9, entity.getImageUrl());
            statement.setInt(10, entity.getId());
            statement.executeUpdate();
        }
        return entity;
    }

    /**
     * gets a Product object from a sql data row
     *
     * @param resultSet the row data
     * @return a product object
     */
    private Product extractProductFromResultSet(ResultSet resultSet) throws SQLException {
        return new Product(
                resultSet.getInt("id"),
                resultSet.getInt("id_category"),
                resultSet.getString("name"),
                resultSet.getString("description"),
                resultSet.getBigDecimal("price"),
                resultSet.getInt("calories"),
                resultSet.getInt("quantity"),
                resultSet.getString("measure_unit"),
                resultSet.getInt("stock"),
                resultSet.getString("image_url")
        );
    }

    /**
     * gets a list of Product objects from a SQL query
     *
     * @param query the query string
     * @return a list of Product objects
     */
    private List<Product> getProductsByQuery(String query) throws SQLException {
        List<Product> products = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                products.add(extractProductFromResultSet(resultSet));
            }
        }
        return products;
    }
}