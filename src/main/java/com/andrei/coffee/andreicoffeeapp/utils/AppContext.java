package com.andrei.coffee.andreicoffeeapp.utils;

import com.andrei.coffee.andreicoffeeapp.service.CategoryService;
import com.andrei.coffee.andreicoffeeapp.service.GameplayService;
import com.andrei.coffee.andreicoffeeapp.service.OrderService;
import com.andrei.coffee.andreicoffeeapp.service.ProductService;
import com.andrei.coffee.andreicoffeeapp.service.ReviewService;
import com.andrei.coffee.andreicoffeeapp.service.UserService;

public class AppContext {

    private static AppContext instance;

    private UserService userService;
    private CategoryService categoryService;
    private ProductService productService;
    private OrderService orderService;
    private ReviewService reviewService;
    private GameplayService gameplayService;

    private AppContext() {
    }

    /**
     * gets the single instance of the application context
     *
     * @return the context instance
     */
    public static AppContext getInstance() {
        if (instance == null) {
            instance = new AppContext();
        }
        return instance;
    }

    /**
     * initializes all required services for the application
     *
     * @param userService the user service component
     * @param categoryService the category service component
     * @param productService the product service component
     * @param orderService the order service component
     * @param reviewService the review service component
     * @param gameplayService the gameplay service component
     */
    public void initializeServices(UserService userService, CategoryService categoryService,
                                   ProductService productService, OrderService orderService,
                                   ReviewService reviewService, GameplayService gameplayService) {
        this.userService = userService;
        this.categoryService = categoryService;
        this.productService = productService;
        this.orderService = orderService;
        this.reviewService = reviewService;
        this.gameplayService = gameplayService;
    }

    /**
     * gets the user service
     *
     * @return the user service instance
     */
    public UserService getUserService() {
        return userService;
    }

    /**
     * gets the category service
     *
     * @return the category service instance
     */
    public CategoryService getCategoryService() {
        return categoryService;
    }

    /**
     * gets the product service
     *
     * @return the product service instance
     */
    public ProductService getProductService() {
        return productService;
    }

    /**
     * gets the order service
     *
     * @return the order service instance
     */
    public OrderService getOrderService() {
        return orderService;
    }

    /**
     * gets the review service
     *
     * @return the review service instance
     */
    public ReviewService getReviewService() {
        return reviewService;
    }

    /**
     * gets the gameplay service
     *
     * @return the gameplay service instance
     */
    public GameplayService getGameplayService() {
        return gameplayService;
    }
}