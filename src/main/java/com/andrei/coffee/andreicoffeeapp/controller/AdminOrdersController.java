package com.andrei.coffee.andreicoffeeapp.controller;

import com.andrei.coffee.andreicoffeeapp.domain.OrderStatus;
import com.andrei.coffee.andreicoffeeapp.domain.dto.OrderDTO;
import com.andrei.coffee.andreicoffeeapp.domain.dto.OrderProductDTO;
import com.andrei.coffee.andreicoffeeapp.service.OrderService;
import com.andrei.coffee.andreicoffeeapp.utils.AppContext;
import com.andrei.coffee.andreicoffeeapp.utils.events.Event;
import com.andrei.coffee.andreicoffeeapp.utils.observer.Observer;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class AdminOrdersController implements Initializable, Observer<Event> {

    // master table
    @FXML private TableView<OrderDTO> ordersTable;
    @FXML private TableColumn<OrderDTO, Integer> orderIdColumn;
    @FXML private TableColumn<OrderDTO, String> usernameColumn;
    @FXML private TableColumn<OrderDTO, String> dateColumn;
    @FXML private TableColumn<OrderDTO, String> statusColumn;

    // details panel
    @FXML private VBox detailsPanel;
    @FXML private Label detailOrderId;
    @FXML private Label detailUsername;
    @FXML private Label detailPoints;
    @FXML private Label detailTotal;
    @FXML private TextArea detailNotes;
    @FXML private ComboBox<OrderStatus> statusComboBox;

    // products table
    @FXML private TableView<OrderProductDTO> productsTable;
    @FXML private TableColumn<OrderProductDTO, String> productNameColumn;
    @FXML private TableColumn<OrderProductDTO, Integer> productQtyColumn;
    @FXML private TableColumn<OrderProductDTO, BigDecimal> productPriceColumn;

    private OrderService orderService;
    private ObservableList<OrderDTO> ordersObservableList;
    private ObservableList<OrderProductDTO> productsObservableList;
    private OrderDTO selectedOrder;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        orderService = AppContext.getInstance().getOrderService();
        orderService.addObserver(this);

        ordersObservableList = FXCollections.observableArrayList();
        productsObservableList = FXCollections.observableArrayList();

        setupTables();

        // populate the dropdown with the enum values
        statusComboBox.setItems(FXCollections.observableArrayList(OrderStatus.values()));

        // listen for row clicks
        ordersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                showOrderDetails(newSelection);
            } else {
                detailsPanel.setDisable(true);
            }
        });

        loadAllOrders();
    }

    private void setupTables() {
        // map master table columns
        orderIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        dateColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getOrderDate().format(formatter))
        );

        ordersTable.setItems(ordersObservableList);

        // map detail table columns
        productNameColumn.setCellValueFactory(new PropertyValueFactory<>("productName"));
        productQtyColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        productPriceColumn.setCellValueFactory(new PropertyValueFactory<>("purchasePrice"));

        productsTable.setItems(productsObservableList);
    }

    private void loadAllOrders() {
        try {
            ordersObservableList.setAll(orderService.getAllOrdersWithUsernames());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // fills the right side panel with data and calculates the total price
    private void showOrderDetails(OrderDTO order) {
        selectedOrder = order;
        detailsPanel.setDisable(false);

        detailOrderId.setText("#" + order.getId());
        detailUsername.setText(order.getUsername());
        detailPoints.setText(String.valueOf(order.getPointsUsed()));

        String notes = order.getAdditionalDetails();
        detailNotes.setText((notes != null && !notes.isEmpty()) ? notes : "No additional details provided.");

        statusComboBox.setValue(order.getStatus());

        try {
            // load products for this order
            List<OrderProductDTO> products = orderService.getProductsForOrder(order.getId());
            productsObservableList.setAll(products);

            // calculate mathematical total
            BigDecimal subtotal = BigDecimal.ZERO;
            for (OrderProductDTO p : products) {
                BigDecimal itemTotal = p.getPurchasePrice().multiply(BigDecimal.valueOf(p.getQuantity()));
                subtotal = subtotal.add(itemTotal);
            }

            // discount is points * 0.10
            BigDecimal discount = BigDecimal.valueOf(order.getPointsUsed()).multiply(new BigDecimal("0.10"));
            BigDecimal finalTotal = subtotal.subtract(discount);

            // make sure total doesn't go below 0 logically
            if (finalTotal.compareTo(BigDecimal.ZERO) < 0) {
                finalTotal = BigDecimal.ZERO;
            }

            detailTotal.setText(String.format("%.2f lei", finalTotal));

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // saves the new status to the database
    @FXML
    public void onUpdateStatus(ActionEvent event) {
        if (selectedOrder == null) return;

        OrderStatus newStatus = statusComboBox.getValue();
        if (newStatus != null && newStatus != selectedOrder.getStatus()) {
            try {
                orderService.updateOrderStatus(selectedOrder.getId(), newStatus);
                // updating will trigger the observer and refresh the table automatically
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // refreshes the list automatically when a new order comes in or status changes
    @Override
    public void update(Event event) {
        Platform.runLater(() -> {
            int selectedIndex = ordersTable.getSelectionModel().getSelectedIndex();
            loadAllOrders();
            // try to keep the same row selected after refresh
            if (selectedIndex >= 0 && selectedIndex < ordersObservableList.size()) {
                ordersTable.getSelectionModel().select(selectedIndex);
            }
        });
    }
}