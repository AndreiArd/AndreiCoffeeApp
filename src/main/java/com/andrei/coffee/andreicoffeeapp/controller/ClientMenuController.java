package com.andrei.coffee.andreicoffeeapp.controller;

import com.andrei.coffee.andreicoffeeapp.domain.Category;
import com.andrei.coffee.andreicoffeeapp.domain.Product;
import com.andrei.coffee.andreicoffeeapp.domain.User;
import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;
import com.andrei.coffee.andreicoffeeapp.service.CategoryService;
import com.andrei.coffee.andreicoffeeapp.service.OrderService;
import com.andrei.coffee.andreicoffeeapp.service.ProductService;
import com.andrei.coffee.andreicoffeeapp.service.UserService;
import com.andrei.coffee.andreicoffeeapp.utils.AppContext;
import com.andrei.coffee.andreicoffeeapp.utils.animation.ParticleBackground;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class ClientMenuController implements Initializable {

    @FXML private Canvas backgroundCanvas;
    @FXML private Label usernameLabel;
    @FXML private Label pointsLabel;
    @FXML private Label highscoreLabel;
    @FXML private ComboBox<Category> categoryComboBox;
    @FXML private TableView<Product> menuTable;
    @FXML private TableColumn<Product, String> nameColumn;
    @FXML private TableColumn<Product, BigDecimal> priceColumn;
    @FXML private TableColumn<Product, Integer> stockColumn;
    @FXML private ImageView productImageView;
    @FXML private Label productNameLabel;
    @FXML private Label productDescLabel;
    @FXML private TextField quantityField;
    @FXML private TableView<CartItem> cartTable;
    @FXML private TableColumn<CartItem, String> cartNameColumn;
    @FXML private TableColumn<CartItem, Integer> cartQtyColumn;
    @FXML private TableColumn<CartItem, BigDecimal> cartTotalColumn;
    @FXML private TextField detailsField;
    @FXML private Label subtotalLabel;
    @FXML private CheckBox usePointsCheckBox;
    @FXML private Label discountLabel;
    @FXML private Label grandTotalLabel;
    @FXML private Label messageLabel;

    private User currentUser;
    private ProductService productService;
    private CategoryService categoryService;
    private OrderService orderService;
    private UserService userService;

    private ObservableList<Product> productMasterList;
    private FilteredList<Product> filteredProductList;
    private ObservableList<Category> categoryObservableList;
    private ObservableList<CartItem> cartObservableList;

    private int calculatedPointsToUse = 0;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // start the visual background
        Platform.runLater(() -> {
            ParticleBackground animation = new ParticleBackground(backgroundCanvas);
            animation.start();
        });

        productService = AppContext.getInstance().getProductService();
        categoryService = AppContext.getInstance().getCategoryService();
        orderService = AppContext.getInstance().getOrderService();
        userService = AppContext.getInstance().getUserService();

        productMasterList = FXCollections.observableArrayList();
        filteredProductList = new FilteredList<>(productMasterList, p -> true);
        categoryObservableList = FXCollections.observableArrayList();
        cartObservableList = FXCollections.observableArrayList();

        // set up table columns
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        stockColumn.setCellValueFactory(new PropertyValueFactory<>("stock"));

        cartNameColumn.setCellValueFactory(new PropertyValueFactory<>("productName"));
        cartQtyColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        cartTotalColumn.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));

        menuTable.setItems(filteredProductList);
        categoryComboBox.setItems(categoryObservableList);
        cartTable.setItems(cartObservableList);

        // filter products when a category is selected
        categoryComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                filteredProductList.setPredicate(p -> p.getIdCategory().equals(newVal.getId()));
            } else {
                filteredProductList.setPredicate(p -> true);
            }
        });

        // show details when a product is clicked
        menuTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                displayProductDetails(newSelection);
            }
        });

        loadCategories();
        loadAvailableProducts();
    }

    // load user data into the header
    public void setLoggedInUser(User user) {
        this.currentUser = user;
        if (currentUser != null) {
            usernameLabel.setText(currentUser.getUsername());
            pointsLabel.setText(String.valueOf(currentUser.getLoyaltyPointsBalance()));
            highscoreLabel.setText(String.valueOf(currentUser.getHighscore()));
            updateGrandTotal();
        }
    }

    // show error or success messages
    private void showMessage(String message, boolean isError) {
        messageLabel.setTextFill(isError ? Color.RED : Color.web("#4cd137"));
        messageLabel.setText(message);
        messageLabel.setVisible(true);
        messageLabel.setManaged(true);
    }

    private void loadCategories() {
        try {
            categoryObservableList.setAll(categoryService.getAllCategories());
        } catch (SQLException e) {
            showMessage("failed to load categories.", true);
        }
    }

    private void loadAvailableProducts() {
        try {
            List<Product> availableProducts = productService.getAvailableProducts();
            productMasterList.setAll(availableProducts);
        } catch (SQLException e) {
            showMessage("failed to load products.", true);
        }
    }

    // display info and image of the selected product
    private void displayProductDetails(Product product) {
        productNameLabel.setText(product.getName());
        productDescLabel.setText(product.getDescription() != null ? product.getDescription() : "No description available.");
        quantityField.setText("1");
        messageLabel.setVisible(false);
        messageLabel.setManaged(false);

        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            File imgFile = new File("src/main/resources/images/product_images/" + product.getImageUrl());
            if (imgFile.exists()) {
                productImageView.setImage(new Image(imgFile.toURI().toString(), 300, 300, false, true));
            } else {
                productImageView.setImage(null);
            }
        } else {
            productImageView.setImage(null);
        }
    }

    // calculate totals and apply discounts
    private void updateGrandTotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : cartObservableList) {
            subtotal = subtotal.add(item.getTotalPrice());
        }
        subtotalLabel.setText(subtotal.setScale(2, RoundingMode.HALF_UP).toString());

        BigDecimal discount = BigDecimal.ZERO;
        calculatedPointsToUse = 0;

        // check if user wants to use points
        if (usePointsCheckBox.isSelected() && currentUser != null && currentUser.getLoyaltyPointsBalance() > 0) {
            BigDecimal pointsValue = new BigDecimal("0.10");
            BigDecimal maxDiscount = new BigDecimal(currentUser.getLoyaltyPointsBalance()).multiply(pointsValue);

            // apply discount without going negative
            if (maxDiscount.compareTo(subtotal) >= 0) {
                discount = subtotal;
                calculatedPointsToUse = discount.divide(pointsValue, RoundingMode.UP).intValue();
            } else {
                discount = maxDiscount;
                calculatedPointsToUse = currentUser.getLoyaltyPointsBalance();
            }
        }

        discountLabel.setText("-" + discount.setScale(2, RoundingMode.HALF_UP).toString());
        BigDecimal total = subtotal.subtract(discount);
        grandTotalLabel.setText(total.setScale(2, RoundingMode.HALF_UP).toString());
    }

    @FXML
    public void onTogglePoints(ActionEvent event) {
        updateGrandTotal();
    }

    // add product to cart and check available stock
    @FXML
    public void onAddToCart(ActionEvent event) {
        Product selectedProduct = menuTable.getSelectionModel().getSelectedItem();

        if (selectedProduct == null) {
            showMessage("please select a product from the menu.", true);
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityField.getText());
            if (quantity <= 0) {
                showMessage("quantity must be greater than zero.", true);
                return;
            }

            if (quantity > selectedProduct.getStock()) {
                showMessage("not enough stock available.", true);
                return;
            }

            // check if product is already in the cart to add quantity instead of a new row
            boolean found = false;
            for (CartItem item : cartObservableList) {
                if (item.getProduct().getId().equals(selectedProduct.getId())) {
                    if (item.getQuantity() + quantity > selectedProduct.getStock()) {
                        showMessage("cannot exceed available stock.", true);
                        return;
                    }
                    item.setQuantity(item.getQuantity() + quantity);
                    found = true;
                    break;
                }
            }

            if (!found) {
                cartObservableList.add(new CartItem(selectedProduct, quantity));
            }

            cartTable.refresh();
            updateGrandTotal();
            showMessage("added to cart.", false);

        } catch (NumberFormatException e) {
            showMessage("invalid quantity format.", true);
        }
    }

    @FXML
    public void onRemoveFromCart(ActionEvent event) {
        CartItem selectedItem = cartTable.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            cartObservableList.remove(selectedItem);
            updateGrandTotal();
            showMessage("item removed.", false);
        }
    }

    // place order, update user points and ask to go back
    @FXML
    public void onPlaceOrder(ActionEvent event) {
        if (cartObservableList.isEmpty()) {
            showMessage("cart is empty.", true);
            return;
        }

        Map<Product, Integer> cartMap = new HashMap<>();
        for (CartItem item : cartObservableList) {
            cartMap.put(item.getProduct(), item.getQuantity());
        }

        String details = detailsField.getText() != null ? detailsField.getText() : "";

        try {
            orderService.placeOrder(currentUser.getId(), cartMap, details, calculatedPointsToUse);

            // update user points in database if they were used
            if (calculatedPointsToUse > 0) {
                int newBalance = currentUser.getLoyaltyPointsBalance() - calculatedPointsToUse;
                currentUser.setLoyaltyPointsBalance(newBalance);
                userService.updateUser(currentUser);
            }

            // clear the form after order is placed
            cartObservableList.clear();
            detailsField.clear();
            usePointsCheckBox.setSelected(false);
            updateGrandTotal();
            loadAvailableProducts();

            pointsLabel.setText(String.valueOf(currentUser.getLoyaltyPointsBalance()));

            // show a confirmation dialog
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Order Placed");
            alert.setHeaderText("Order placed successfully!");
            alert.setContentText("Do you want to return to the main dashboard?");

            ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.YES);
            ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.NO);
            alert.getButtonTypes().setAll(yesButton, noButton);

            Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            alert.showAndWait().ifPresent(type -> {
                if (type == yesButton) {
                    executeReturnToDashboard(currentStage);
                }
            });

        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("database error occurred while placing order.", true);
        }
    }

    @FXML
    public void onBackToDashboard(ActionEvent event) {
        executeReturnToDashboard((Stage) ((Node) event.getSource()).getScene().getWindow());
    }

    // load the previous client controller
    private void executeReturnToDashboard(Stage stage) {
        try {
            URL resourceUrl = getClass().getResource("/client-dashboard-view.fxml");
            FXMLLoader loader = new FXMLLoader(resourceUrl);
            Parent root = loader.load();

            ClientController clientController = loader.getController();
            clientController.setLoggedInUser(currentUser);

            Scene scene = new Scene(root, 800, 600);
            URL stylesheetUrl = getClass().getResource("/style.css");
            if (stylesheetUrl != null) {
                scene.getStylesheets().add(stylesheetUrl.toExternalForm());
            }

            stage.setScene(scene);
            stage.setTitle("Andrei's Coffee App - Client Dashboard");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showMessage("failed to load dashboard.", true);
        }
    }

    // simple class for rows in the cart table
    public static class CartItem {
        private final Product product;
        private int quantity;

        public CartItem(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }

        public Product getProduct() { return product; }
        public String getProductName() { return product.getName(); }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public BigDecimal getTotalPrice() { return product.getPrice().multiply(new BigDecimal(quantity)); }
    }
}