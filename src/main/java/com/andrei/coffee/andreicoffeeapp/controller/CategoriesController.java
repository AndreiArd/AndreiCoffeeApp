package com.andrei.coffee.andreicoffeeapp.controller;

import com.andrei.coffee.andreicoffeeapp.domain.Category;
import com.andrei.coffee.andreicoffeeapp.exception.ResourceNotFoundException;
import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;
import com.andrei.coffee.andreicoffeeapp.service.CategoryService;
import com.andrei.coffee.andreicoffeeapp.utils.AppContext;
import com.andrei.coffee.andreicoffeeapp.utils.animation.ParticleBackground;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.paint.Color;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class CategoriesController implements Initializable {

    @FXML private Canvas backgroundCanvas;
    @FXML private TableView<Category> categoryTable;
    @FXML private TableColumn<Category, Integer> idColumn;
    @FXML private TableColumn<Category, String> nameColumn;
    @FXML private TableColumn<Category, String> descriptionColumn;
    @FXML private TextField nameField;
    @FXML private TextField descriptionField;
    @FXML private Label messageLabel;
    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearButton;

    private CategoryService categoryService;
    private ObservableList<Category> categoryObservableList;

    /**
     * initializes the controller components, sets up the table columns and loads data
     *
     * @param location the location used to resolve relative paths
     * @param resources the resources used to localize the root object
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        Platform.runLater(() -> {
            ParticleBackground animation = new ParticleBackground(backgroundCanvas);
            animation.start();
        });

        categoryService = AppContext.getInstance().getCategoryService();
        categoryObservableList = FXCollections.observableArrayList();

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

        categoryTable.setItems(categoryObservableList);

        categoryTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateFields(newSelection);
            }
        });

        loadCategories();
    }

    /**
     * displays a colored message on the screen
     *
     * @param message the text to be displayed
     * @param isError boolean flag to determine the message color
     */
    private void showMessage(String message, boolean isError) {
        if (isError) {
            messageLabel.setTextFill(Color.RED);
        } else {
            messageLabel.setTextFill(Color.web("#4cd137"));
        }
        messageLabel.setText(message);
        messageLabel.setVisible(true);
        messageLabel.setManaged(true);
    }

    /**
     * hides the message label
     */
    private void hideMessage() {
        messageLabel.setVisible(false);
        messageLabel.setManaged(false);
    }

    /**
     * fetches all categories from the database and updates the table view
     */
    private void loadCategories() {
        try {
            List<Category> categories = categoryService.getAllCategories();
            categoryObservableList.setAll(categories);
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("failed to load categories from database.", true);
        }
    }

    /**
     * populates the input fields with data from the selected category object
     *
     * @param category the selected category object
     */
    private void populateFields(Category category) {
        nameField.setText(category.getName());
        descriptionField.setText(category.getDescription() != null ? category.getDescription() : "");
        hideMessage();
    }

    /**
     * clears the input fields and removes table selection
     */
    @FXML
    public void onClearFields(ActionEvent event) {
        nameField.clear();
        descriptionField.clear();
        categoryTable.getSelectionModel().clearSelection();
        hideMessage();
    }

    /**
     * reads inputs, validates data and adds a new category
     *
     * @param event the action event triggered by the add button
     */
    @FXML
    public void onAddCategory(ActionEvent event) {
        String name = nameField.getText();
        String description = descriptionField.getText();

        if (name == null || name.trim().isEmpty()) {
            showMessage("category name cannot be empty.", true);
            return;
        }

        try {
            categoryService.addNewCategory(name, description);
            showMessage("category added successfully.", false);
            loadCategories();
            onClearFields(null);
        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("database error occurred during creation.", true);
        }
    }

    /**
     * reads inputs, updates the selected category data and saves changes
     *
     * @param event the action event triggered by the update button
     */
    @FXML
    public void onUpdateCategory(ActionEvent event) {
        Category selectedCategory = categoryTable.getSelectionModel().getSelectedItem();

        if (selectedCategory == null) {
            showMessage("please select a category from the table to update.", true);
            return;
        }

        String newName = nameField.getText();
        String newDescription = descriptionField.getText();

        if (newName == null || newName.trim().isEmpty()) {
            showMessage("category name cannot be empty.", true);
            return;
        }

        try {
            selectedCategory.setName(newName);
            selectedCategory.setDescription(newDescription);

            categoryService.updateCategory(selectedCategory);
            showMessage("category updated successfully.", false);
            loadCategories();
            categoryTable.refresh();
        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("database error occurred during update.", true);
        }
    }

    /**
     * deletes the selected category from the database
     *
     * @param event the action event triggered by the delete button
     */
    @FXML
    public void onDeleteCategory(ActionEvent event) {
        Category selectedCategory = categoryTable.getSelectionModel().getSelectedItem();

        if (selectedCategory == null) {
            showMessage("please select a category from the table to delete.", true);
            return;
        }

        try {
            categoryService.deleteCategory(selectedCategory.getId());
            showMessage("category deleted successfully.", false);
            loadCategories();
            onClearFields(null);
        } catch (ValidationException | ResourceNotFoundException e) {
            showMessage(e.getMessage(), true);
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("database error occurred during deletion.", true);
        }
    }
}