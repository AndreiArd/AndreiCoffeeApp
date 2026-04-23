package com.andrei.coffee.andreicoffeeapp.domain;

import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;

/**
 * represents a product category
 */
public class Category implements Entity<Integer> {
    private Integer idCategory;
    private String name;
    private String description;

    /**
     * creates a category without id and checks if name is valid
     */
    public Category(String name, String description) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("category name cannot be null or empty");
        }
        this.name = name;
        this.description = description;
    }

    /**
     * creates a category with id and checks if name is valid
     */
    public Category(Integer idCategory, String name, String description) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("category name cannot be null or empty");
        }
        this.idCategory = idCategory;
        this.name = name;
        this.description = description;
    }

    @Override
    public Integer getId() { return idCategory; }
    public String getName() { return name; }
    public String getDescription() { return description; }

    @Override
    public void setId(Integer idCategory) { this.idCategory = idCategory; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return name;
    }
}