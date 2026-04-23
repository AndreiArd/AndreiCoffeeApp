package com.andrei.coffee.andreicoffeeapp.service;

import com.andrei.coffee.andreicoffeeapp.domain.ActivityLog;
import com.andrei.coffee.andreicoffeeapp.domain.Product;
import com.andrei.coffee.andreicoffeeapp.exception.ResourceNotFoundException;
import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;
import com.andrei.coffee.andreicoffeeapp.repository.ActivityLogDbRepository;
import com.andrei.coffee.andreicoffeeapp.repository.ProductDbRepository;
import com.andrei.coffee.andreicoffeeapp.utils.events.ChangeEventType;
import com.andrei.coffee.andreicoffeeapp.utils.events.Event;
import com.andrei.coffee.andreicoffeeapp.utils.events.ProductEvent;
import com.andrei.coffee.andreicoffeeapp.utils.observer.ConcreteObservable;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProductService extends ConcreteObservable<Event>{

    private final ProductDbRepository productRepository;
    private final ActivityLogDbRepository logRepository;

    public ProductService(ProductDbRepository productRepository) {
        this.productRepository = productRepository;
        this.logRepository = new ActivityLogDbRepository();
    }

    // sends a refresh signal to the open windows without using the db
    public void triggerInternalRefresh() {
        notifyObservers(new ProductEvent(ChangeEventType.PRODUCT_UPDATED, null));
    }

    public List<Product> getAllProducts() throws SQLException {
        return productRepository.findAll();
    }

    public List<Product> getAvailableProducts() throws SQLException {
        List<Product> allProducts = productRepository.findAll();
        allProducts.removeIf(product -> product.getStock() <= 0);
        return allProducts;
    }

    public List<Product> getProductsByCategory(int categoryId) throws SQLException {
        return productRepository.findByCategory(categoryId);
    }

    // adds a new product and saves a log entry
    public Product addNewProduct(int categoryId, String name, String description, BigDecimal price, int calories, int quantity, String measureUnit, int stock, String imageUrl) throws SQLException {
        if (price.compareTo(BigDecimal.ZERO) < 0 || stock < 0) {
            throw new ValidationException("price and stock cannot be negative");
        }

        if (productRepository.existsByName(name)) {
            throw new ValidationException("product name already exists");
        }

        Product newProduct = new Product(null, categoryId, name, description, price, calories, quantity, measureUnit, stock, imageUrl);
        Product savedProduct = productRepository.save(newProduct);

        ActivityLog log = new ActivityLog("PRODUCT_ADDED", "New product added: " + name, savedProduct.getId());
        logRepository.save(log);

        notifyObservers(new ProductEvent(ChangeEventType.PRODUCT_ADDED, savedProduct));
        return savedProduct;
    }

    // updates a product and saves a log entry
    public Product updateProduct(Product product) throws SQLException {
        if (product.getPrice().compareTo(BigDecimal.ZERO) < 0 || product.getStock() < 0) {
            throw new ValidationException("price and stock cannot be negative");
        }

        Product savedProduct = productRepository.save(product);

        ActivityLog log = new ActivityLog("PRODUCT_UPDATED", "Product updated: " + product.getName(), savedProduct.getId());
        logRepository.save(log);

        notifyObservers(new ProductEvent(ChangeEventType.PRODUCT_UPDATED, savedProduct));
        return savedProduct;
    }

    // deletes a product and saves a log entry
    public void deleteProduct(int productId) throws SQLException {
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (optionalProduct.isPresent()) {
            Product p = optionalProduct.get();
            productRepository.delete(productId);

            ActivityLog log = new ActivityLog("PRODUCT_DELETED", "Product deleted: " + p.getName(), productId);
            logRepository.save(log);

            notifyObservers(new ProductEvent(ChangeEventType.PRODUCT_DELETED, p));
        }
    }

    // adds stock and saves a log entry
    public void addStock(int productId, int addedQuantity) throws SQLException {
        if (addedQuantity <= 0) {
            throw new ValidationException("added quantity must be positive");
        }

        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (optionalProduct.isEmpty()) {
            throw new ResourceNotFoundException("product not found");
        }

        productRepository.incrementStock(productId, addedQuantity);

        Product p = optionalProduct.get();
        ActivityLog log = new ActivityLog("STOCK_UPDATED", "Added " + addedQuantity + " stock for: " + p.getName(), productId);
        logRepository.save(log);

        Optional<Product> updatedProduct = productRepository.findById(productId);
        updatedProduct.ifPresent(product -> notifyObservers(new ProductEvent(ChangeEventType.PRODUCT_UPDATED, product)));
    }

    // removes stock and saves a log entry
    public void removeStock(int productId, int removedQuantity) throws SQLException {
        if (removedQuantity <= 0) {
            throw new ValidationException("removed quantity must be positive");
        }

        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (optionalProduct.isEmpty()) {
            throw new ResourceNotFoundException("product not found");
        }

        Product product = optionalProduct.get();
        if (product.getStock() < removedQuantity) {
            throw new ValidationException("not enough stock to remove");
        }

        productRepository.decrementStock(productId, removedQuantity);

        ActivityLog log = new ActivityLog("STOCK_UPDATED", "Removed " + removedQuantity + " stock from: " + product.getName(), productId);
        logRepository.save(log);

        Optional<Product> updatedProduct = productRepository.findById(productId);
        updatedProduct.ifPresent(p -> notifyObservers(new ProductEvent(ChangeEventType.PRODUCT_UPDATED, p)));
    }
}