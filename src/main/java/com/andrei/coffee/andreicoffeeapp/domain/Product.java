package com.andrei.coffee.andreicoffeeapp.domain;

import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;

import java.math.BigDecimal;

/**
 * represents a coffee shop product
 */
public class Product implements Entity<Integer> {
    private Integer id;
    private Integer idCategory;
    private String name;
    private String description;
    private BigDecimal price;
    private int calories;
    private int quantity;
    private String measureUnit;
    private int stock;
    private String imageUrl;

    /**
     * creates a product and makes sure values are valid
     */
    public Product(Integer id, Integer idCategory, String name, String description,
                   BigDecimal price, int calories, int quantity, String measureUnit, int stock, String imageUrl) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("product name cannot be null or empty");
        }
        if (price.compareTo(BigDecimal.ZERO) < 0 || calories < 0 || quantity < 0 || stock < 0) {
            throw new ValidationException("invalid numeric values for product");
        }
        if(imageUrl == null || imageUrl.trim().isEmpty()){
            throw new ValidationException("product imageUrl cannot be null or empty");
        }
        this.id = id;
        this.idCategory = idCategory;
        this.name = name;
        this.description = description;
        this.price = price;
        this.calories = calories;
        this.quantity = quantity;
        this.measureUnit = measureUnit;
        this.stock = stock;
        this.imageUrl = imageUrl;
    }

    @Override
    public Integer getId() { return id; }
    public Integer getIdCategory() { return idCategory; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public int getCalories() { return calories; }
    public int getQuantity() { return quantity; }
    public String getMeasureUnit() { return measureUnit; }
    public int getStock() { return stock; }
    public String getImageUrl() { return imageUrl; }


    @Override
    public void setId(Integer id) { this.id = id; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setStock(int stock) { this.stock = stock; }
    public void setDescription(String description) { this.description = description; }
    public void setCalories(int calories) { this.calories = calories; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setMeasureUnit(String measureUnit) { this.measureUnit = measureUnit; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setIdCategory(Integer idCategory) { this.idCategory = idCategory; }
    public void setName(String name) { this.name = name; }
}