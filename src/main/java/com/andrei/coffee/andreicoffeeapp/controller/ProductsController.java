package com.andrei.coffee.andreicoffeeapp.controller;

import com.andrei.coffee.andreicoffeeapp.domain.Category;
import com.andrei.coffee.andreicoffeeapp.domain.Product;
import com.andrei.coffee.andreicoffeeapp.exception.ResourceNotFoundException;
import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;
import com.andrei.coffee.andreicoffeeapp.service.CategoryService;
import com.andrei.coffee.andreicoffeeapp.service.ProductService;
import com.andrei.coffee.andreicoffeeapp.utils.AppContext;
import com.andrei.coffee.andreicoffeeapp.utils.animation.ParticleBackground;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class ProductsController implements Initializable {

    @FXML private Canvas backgroundCanvas;

    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, Integer> idColumn;
    @FXML private TableColumn<Product, String> nameColumn;
    @FXML private TableColumn<Product, BigDecimal> priceColumn;
    @FXML private TableColumn<Product, Integer> stockColumn;
    @FXML private TableColumn<Product, String> measureUnitColumn;
    @FXML private TableColumn<Product, Integer> caloriesColumn;

    @FXML private ComboBox<Category> categoryComboBox;
    @FXML private Label filterStatusLabel;

    @FXML private TextField nameField;
    @FXML private TextField priceField;
    @FXML private TextField stockField;
    @FXML private TextField quantityField;
    @FXML private TextField measureUnitField;
    @FXML private TextField caloriesField;
    @FXML private TextField imageUrlField;
    @FXML private TextField descriptionField;
    @FXML private ImageView productImageView;

    @FXML private Label messageLabel;
    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearButton;

    private ProductService productService;
    private CategoryService categoryService;

    private ObservableList<Product> productMasterList;
    private FilteredList<Product> filteredProductList;
    private ObservableList<Category> categoryObservableList;

    private File selectedImageFile = null;

    /**
     * initializes the controller components, sets up the table columns, lists and loads data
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

        productService = AppContext.getInstance().getProductService();
        categoryService = AppContext.getInstance().getCategoryService();

        productMasterList = FXCollections.observableArrayList();
        filteredProductList = new FilteredList<>(productMasterList, p -> true);
        categoryObservableList = FXCollections.observableArrayList();

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        stockColumn.setCellValueFactory(new PropertyValueFactory<>("stock"));
        measureUnitColumn.setCellValueFactory(new PropertyValueFactory<>("measureUnit"));
        caloriesColumn.setCellValueFactory(new PropertyValueFactory<>("calories"));

        productTable.setItems(filteredProductList);
        categoryComboBox.setItems(categoryObservableList);

        categoryComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            updateFilter(newVal);
        });

        productTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateFields(newSelection);
            }
        });

        loadCategories();
        loadProducts();
    }

    /**
     * updates the table filter predicate and the text of the status label
     *
     * @param selectedCategory the category chosen in the combobox
     */
    private void updateFilter(Category selectedCategory) {
        if (selectedCategory == null) {
            filteredProductList.setPredicate(p -> true);
            filterStatusLabel.setText("Showing all products");
        } else {
            filteredProductList.setPredicate(p -> p.getIdCategory().equals(selectedCategory.getId()));
            filterStatusLabel.setText("Showing products from " + selectedCategory.getName() + " Category");
        }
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
     * fetches all categories to populate the combo box
     */
    private void loadCategories() {
        try {
            List<Category> categories = categoryService.getAllCategories();
            categoryObservableList.setAll(categories);
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("failed to load categories.", true);
        }
    }

    /**
     * fetches all products from the database and updates the master list
     */
    private void loadProducts() {
        try {
            List<Product> products = productService.getAllProducts();
            productMasterList.setAll(products);
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("failed to load products from database.", true);
        }
    }

    /**
     * populates the input fields and loads the stretched image for the selected product
     *
     * @param product the selected product object
     */
    private void populateFields(Product product) {
        nameField.setText(product.getName());
        priceField.setText(product.getPrice().toString());
        stockField.setText(String.valueOf(product.getStock()));
        quantityField.setText(String.valueOf(product.getQuantity()));
        measureUnitField.setText(product.getMeasureUnit());
        caloriesField.setText(String.valueOf(product.getCalories()));
        imageUrlField.setText(product.getImageUrl());
        descriptionField.setText(product.getDescription() != null ? product.getDescription() : "");
        selectedImageFile = null;

        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            File imgFile = new File("src/main/resources/images/product_images/" + product.getImageUrl());
            if (imgFile.exists()) {
                productImageView.setImage(new Image(imgFile.toURI().toString(), 500, 500, false, true));
            } else {
                productImageView.setImage(null);
            }
        } else {
            productImageView.setImage(null);
        }

        hideMessage();
    }

    /**
     * clears the input fields, removes table selection and unloads the image
     */
    @FXML
    public void onClearFields(ActionEvent event) {
        nameField.clear();
        priceField.clear();
        stockField.clear();
        quantityField.clear();
        measureUnitField.clear();
        caloriesField.clear();
        imageUrlField.clear();
        descriptionField.clear();
        selectedImageFile = null;
        productImageView.setImage(null);
        productTable.getSelectionModel().clearSelection();
        hideMessage();
    }

    /**
     * opens a file dialog to select an image and previews it in a stretched format
     *
     * @param event the action event triggered by the upload button
     */
    @FXML
    public void onUploadImage(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Product Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            selectedImageFile = file;
            imageUrlField.setText(file.getName());
            productImageView.setImage(new Image(file.toURI().toString(), 500, 500, false, true));
        }
    }

    /**
     * resizes the image to 500x500 and saves it to the resources directory
     *
     * @param sourceFile the original selected image file
     * @param fileName the final name of the file to be saved
     * @throws IOException if directory creation or file writing fails
     */
    private void saveAndResizeImage(File sourceFile, String fileName) throws IOException {
        Path dirPath = Paths.get("src/main/resources/images/product_images");
        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }

        File destFile = dirPath.resolve(fileName).toFile();

        BufferedImage originalImage = ImageIO.read(sourceFile);
        BufferedImage resizedImage = new BufferedImage(500, 500, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g = resizedImage.createGraphics();
        g.drawImage(originalImage, 0, 0, 500, 500, null);
        g.dispose();

        ImageIO.write(resizedImage, "png", destFile);
    }

    /**
     * reads inputs, validates data, processes the image and adds a new product
     *
     * @param event the action event triggered by the add button
     */
    @FXML
    public void onAddProduct(ActionEvent event) {
        Category activeCategory = categoryComboBox.getValue();

        if (activeCategory == null) {
            showMessage("please select a category from the filter first.", true);
            return;
        }

        if (selectedImageFile == null) {
            showMessage("please upload an image.", true);
            return;
        }

        try {
            String name = nameField.getText();
            String description = descriptionField.getText();
            BigDecimal price = new BigDecimal(priceField.getText());
            int stock = Integer.parseInt(stockField.getText());
            int quantity = Integer.parseInt(quantityField.getText());
            String measureUnit = measureUnitField.getText();
            int calories = Integer.parseInt(caloriesField.getText());

            Product savedProduct = productService.addNewProduct(
                    activeCategory.getId(),
                    name,
                    description,
                    price,
                    calories,
                    quantity,
                    measureUnit,
                    stock,
                    "pending.png"
            );

            String fileName = savedProduct.getId() + ".png";
            saveAndResizeImage(selectedImageFile, fileName);

            savedProduct.setImageUrl(fileName);
            productService.updateProduct(savedProduct);

            showMessage("product added successfully.", false);
            loadProducts();
            onClearFields(null);

        } catch (NumberFormatException e) {
            showMessage("invalid numeric format.", true);
        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        } catch (SQLException | IOException e) {
            e.printStackTrace();
            showMessage("database or file system error occurred.", true);
        }
    }

    /**
     * reads inputs, updates the selected product data, replaces the image if needed and saves changes
     *
     * @param event the action event triggered by the update button
     */
    @FXML
    public void onUpdateProduct(ActionEvent event) {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();
        Category activeCategory = categoryComboBox.getValue();

        if (selectedProduct == null) {
            showMessage("please select a product to update.", true);
            return;
        }

        if (activeCategory == null) {
            showMessage("please select a category from the filter first.", true);
            return;
        }

        try {
            selectedProduct.setIdCategory(activeCategory.getId());
            selectedProduct.setName(nameField.getText());
            selectedProduct.setDescription(descriptionField.getText());
            selectedProduct.setPrice(new BigDecimal(priceField.getText()));
            selectedProduct.setStock(Integer.parseInt(stockField.getText()));
            selectedProduct.setQuantity(Integer.parseInt(quantityField.getText()));
            selectedProduct.setMeasureUnit(measureUnitField.getText());
            selectedProduct.setCalories(Integer.parseInt(caloriesField.getText()));

            if (selectedImageFile != null) {
                String fileName = selectedProduct.getId() + ".png";
                saveAndResizeImage(selectedImageFile, fileName);
                selectedProduct.setImageUrl(fileName);
            }

            productService.updateProduct(selectedProduct);
            showMessage("product updated successfully.", false);
            loadProducts();
            productTable.refresh();
            selectedImageFile = null;

        } catch (NumberFormatException e) {
            showMessage("invalid numeric format.", true);
        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        } catch (SQLException | IOException e) {
            e.printStackTrace();
            showMessage("database or file system error occurred.", true);
        }
    }

    /**
     * deletes the selected product from the database
     *
     * @param event the action event triggered by the delete button
     */
    @FXML
    public void onDeleteProduct(ActionEvent event) {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();

        if (selectedProduct == null) {
            showMessage("please select a product to delete.", true);
            return;
        }

        try {
            productService.deleteProduct(selectedProduct.getId());
            showMessage("product deleted successfully.", false);
            loadProducts();
            onClearFields(null);
        } catch (ValidationException | ResourceNotFoundException e) {
            showMessage(e.getMessage(), true);
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("database error occurred during deletion.", true);
        }
    }
}