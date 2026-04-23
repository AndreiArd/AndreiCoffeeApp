package com.andrei.coffee.andreicoffeeapp;

import com.andrei.coffee.andreicoffeeapp.repository.*;
import com.andrei.coffee.andreicoffeeapp.service.*;
import com.andrei.coffee.andreicoffeeapp.utils.AppContext;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {

    /**
     * registers custom fonts into the graphics environment
     */
    private void setupFonts() {
        javafx.scene.text.Font.loadFont(getClass().getResourceAsStream("/fonts/Outfit-SemiBold.ttf"), 16);
    }

    /**
     * configures the application dependencies and opens the first screen
     *
     * @param stage the primary window of the application
     * @throws IOException if the fxml file is missing or cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        setupFonts();


        UserDbRepository userRepo = new UserDbRepository();
        CategoryDbRepository categoryRepo = new CategoryDbRepository();
        ProductDbRepository productRepo = new ProductDbRepository();
        OrderDbRepository orderRepo = new OrderDbRepository();
        OrderProductDbRepository orderProductRepo = new OrderProductDbRepository();
        ReviewDbRepository reviewRepo = new ReviewDbRepository();
        GameplayDbRepository gameplayRepo = new GameplayDbRepository();


        UserService userService = new UserService(userRepo);
        CategoryService categoryService = new CategoryService(categoryRepo, productRepo);
        ProductService productService = new ProductService(productRepo);
        OrderService orderService = new OrderService(orderRepo, orderProductRepo, productRepo);
        ReviewService reviewService = new ReviewService(reviewRepo);
        GameplayService gameplayService = new GameplayService(gameplayRepo, userRepo);


        AppContext.getInstance().initializeServices(
                userService,
                categoryService,
                productService,
                orderService,
                reviewService,
                gameplayService
        );

        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/login-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);

        stage.setTitle("Andrei's Coffee");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * launches the java application
     *
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch();
    }
}