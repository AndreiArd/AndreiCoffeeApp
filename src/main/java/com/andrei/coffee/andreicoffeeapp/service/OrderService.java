package com.andrei.coffee.andreicoffeeapp.service;

import com.andrei.coffee.andreicoffeeapp.domain.*;
import com.andrei.coffee.andreicoffeeapp.domain.dto.OrderDTO;
import com.andrei.coffee.andreicoffeeapp.domain.dto.OrderProductDTO;
import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;
import com.andrei.coffee.andreicoffeeapp.repository.*;
import com.andrei.coffee.andreicoffeeapp.utils.events.ChangeEventType;
import com.andrei.coffee.andreicoffeeapp.utils.events.Event;
import com.andrei.coffee.andreicoffeeapp.utils.events.OrderEvent;
import com.andrei.coffee.andreicoffeeapp.utils.observer.ConcreteObservable;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class OrderService extends ConcreteObservable<Event> {

    private final OrderDbRepository orderRepository;
    private final OrderProductDbRepository orderProductRepository;
    private final ProductDbRepository productRepository;
    private final ActivityLogDbRepository logRepository;

    public OrderService(OrderDbRepository orderRepository, OrderProductDbRepository orderProductRepository, ProductDbRepository productRepository) {
        this.orderRepository = orderRepository;
        this.orderProductRepository = orderProductRepository;
        this.productRepository = productRepository;
        this.logRepository = new ActivityLogDbRepository();
    }

    // sends a refresh signal to the ui without using the database
    public void triggerInternalRefresh() {
        notifyObservers(new OrderEvent(ChangeEventType.ORDER_PLACED, null));
    }

    // places a new order, updates stock and adds an activity log
    public Order placeOrder(int userId, Map<Product, Integer> cart, String additionalDetails, int pointsUsed) throws SQLException {
        // check if we have enough stock for all products
        for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
            Product product = entry.getKey();
            int requestedQuantity = entry.getValue();

            if (product.getStock() < requestedQuantity) {
                throw new ValidationException("not enough stock for product " + product.getName());
            }
        }

        Order savedOrder;

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false); // start transaction

            try {
                // save the main order
                Order newOrder = new Order(userId, additionalDetails, pointsUsed, OrderStatus.PENDING);
                savedOrder = orderRepository.save(newOrder);

                // save products and update stock
                for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
                    Product product = entry.getKey();
                    int quantity = entry.getValue();

                    OrderProduct orderProduct = new OrderProduct(savedOrder.getId(), product.getId(), quantity, product.getPrice());
                    orderProductRepository.save(orderProduct);

                    product.setStock(product.getStock() - quantity);
                    productRepository.save(product);
                }

                // add a log entry so the admin can see it
                ActivityLog log = new ActivityLog("ORDER_PLACED", "New order placed by User ID: " + userId, savedOrder.getId());
                logRepository.save(log);

                connection.commit();
            } catch (Exception e) {
                connection.rollback(); // cancel if something fails
                throw e;
            }
        }

        notifyObservers(new OrderEvent(ChangeEventType.ORDER_PLACED, savedOrder));
        return savedOrder;
    }

    public List<Order> getPendingOrders() throws SQLException {
        return orderRepository.findAllPendingOrders();
    }

    public void updateOrderStatus(int orderId, OrderStatus newStatus) throws SQLException {
        orderRepository.updateStatus(orderId, newStatus);
        Optional<Order> updatedOrder = orderRepository.findById(orderId);
        updatedOrder.ifPresent(order ->
                notifyObservers(new OrderEvent(ChangeEventType.ORDER_STATUS_UPDATED, order))
        );
    }

    public List<OrderProduct> getOrderDetails(int orderId) throws SQLException {
        return orderProductRepository.findByOrderId(orderId);
    }

    // gets the list of order DTOs for the master table
    public List<OrderDTO> getAllOrdersWithUsernames() throws SQLException {
        return orderRepository.findAllOrdersWithUsernames();
    }

    // gets the products for the details table
    public List<OrderProductDTO> getProductsForOrder(int orderId) throws SQLException {
        return orderProductRepository.findProductsForOrder(orderId);
    }
}