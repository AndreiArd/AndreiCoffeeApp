package com.andrei.coffee.andreicoffeeapp.service;

import com.andrei.coffee.andreicoffeeapp.domain.ActivityLog;
import com.andrei.coffee.andreicoffeeapp.domain.Category;
import com.andrei.coffee.andreicoffeeapp.exception.ResourceNotFoundException;
import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;
import com.andrei.coffee.andreicoffeeapp.repository.ActivityLogDbRepository;
import com.andrei.coffee.andreicoffeeapp.repository.CategoryDbRepository;
import com.andrei.coffee.andreicoffeeapp.repository.ProductDbRepository;
import com.andrei.coffee.andreicoffeeapp.utils.events.CategoryEvent;
import com.andrei.coffee.andreicoffeeapp.utils.events.ChangeEventType;
import com.andrei.coffee.andreicoffeeapp.utils.events.Event;
import com.andrei.coffee.andreicoffeeapp.utils.observer.ConcreteObservable;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class CategoryService extends ConcreteObservable<Event> {

    private final CategoryDbRepository categoryRepository;
    private final ProductDbRepository productRepository;
    private final ActivityLogDbRepository logRepository;

    public CategoryService(CategoryDbRepository categoryRepository, ProductDbRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.logRepository = new ActivityLogDbRepository();
    }

    // sends a refresh signal to the open windows without using the db
    public void triggerInternalRefresh() {
        notifyObservers(new CategoryEvent(ChangeEventType.CATEGORY_UPDATED, null));
    }

    public List<Category> getAllCategories() throws SQLException {
        return categoryRepository.findAll();
    }

    // creates a new category and logs the action
    public Category addNewCategory(String name, String description) throws SQLException {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("category name cannot be empty");
        }
        if (categoryRepository.existsByName(name)) {
            throw new ValidationException("category name already exists");
        }

        Category newCategory = new Category(name, description);
        Category savedCategory = categoryRepository.save(newCategory);

        // add to live feed
        ActivityLog log = new ActivityLog("CATEGORY_ADDED", "New category added: " + name, savedCategory.getId());
        logRepository.save(log);

        notifyObservers(new CategoryEvent(ChangeEventType.CATEGORY_ADDED, savedCategory));
        return savedCategory;
    }

    // updates an existing category and logs the action
    public Category updateCategory(Category category) throws SQLException {
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new ValidationException("category name cannot be empty");
        }

        Category updatedCategory = categoryRepository.save(category);

        // add to live feed
        ActivityLog log = new ActivityLog("CATEGORY_UPDATED", "Category updated: " + category.getName(), updatedCategory.getId());
        logRepository.save(log);

        notifyObservers(new CategoryEvent(ChangeEventType.CATEGORY_UPDATED, updatedCategory));
        return updatedCategory;
    }

    // deletes a category and logs the action
    public void deleteCategory(int categoryId) throws SQLException {
        Optional<Category> optionalCategory = categoryRepository.findById(categoryId);

        if (optionalCategory.isEmpty()) {
            throw new ResourceNotFoundException("category does not exist");
        }

        if (!productRepository.findByCategory(categoryId).isEmpty()) {
            throw new ValidationException("category contains products and cannot be deleted");
        }

        Category categoryToDelete = optionalCategory.get();
        categoryRepository.delete(categoryId);

        // add to live feed
        ActivityLog log = new ActivityLog("CATEGORY_DELETED", "Category deleted: " + categoryToDelete.getName(), categoryId);
        logRepository.save(log);

        notifyObservers(new CategoryEvent(ChangeEventType.CATEGORY_DELETED, categoryToDelete));
    }
}