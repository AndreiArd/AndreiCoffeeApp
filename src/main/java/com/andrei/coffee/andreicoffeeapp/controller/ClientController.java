package com.andrei.coffee.andreicoffeeapp.controller;

import com.andrei.coffee.andreicoffeeapp.domain.User;
import com.andrei.coffee.andreicoffeeapp.utils.animation.ParticleBackground;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class ClientController implements Initializable {

    @FXML private Canvas backgroundCanvas;
    @FXML private Label usernameLabel;
    @FXML private Label pointsLabel;
    @FXML private Label highscoreLabel;
    @FXML private Label messageLabel;

    private User currentUser;

    /**
     * initializes the controller components and sets up the background animation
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
    }

    /**
     * populates the dashboard with data from the authenticated user object
     *
     * @param user the authenticated user object
     */
    public void setLoggedInUser(User user) {
        this.currentUser = user;
        if (currentUser != null) {
            usernameLabel.setText(currentUser.getUsername());
            pointsLabel.setText(String.valueOf(currentUser.getLoyaltyPointsBalance()));
            highscoreLabel.setText(String.valueOf(currentUser.getHighscore()));
        }
    }

    /**
     * triggers the opening of the menu and ordering window, closing the current dashboard
     *
     * @param event the action event triggered by the menu button
     */
    @FXML
    public void onOpenMenu(ActionEvent event) {
        try {
            URL resourceUrl = getClass().getResource("/client-menu-view.fxml");
            if (resourceUrl == null) {
                System.err.println("Error: Could not find /client-menu-view.fxml");
                return;
            }

            FXMLLoader loader = new FXMLLoader(resourceUrl);
            Parent root = loader.load();

            ClientMenuController menuController = loader.getController();
            menuController.setLoggedInUser(currentUser);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            Scene scene = new Scene(root, 1000, 700);

            URL stylesheetUrl = getClass().getResource("/style.css");
            if (stylesheetUrl != null) {
                scene.getStylesheets().add(stylesheetUrl.toExternalForm());
            }

            stage.setScene(scene);
            stage.setTitle("Andrei's Coffee App - Browse & Order");
            stage.centerOnScreen();
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Could not load the menu interface.");
        }
    }

    // opens the reviews window
    @FXML
    public void onOpenReviews(ActionEvent event) {
        try {
            URL resourceUrl = getClass().getResource("/client-reviews-view.fxml");
            FXMLLoader loader = new FXMLLoader(resourceUrl);
            Parent root = loader.load();

            ClientReviewsController reviewsController = loader.getController();
            reviewsController.setLoggedInUser(currentUser);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root, 1000, 700);

            URL stylesheetUrl = getClass().getResource("/style.css");
            if (stylesheetUrl != null) {
                scene.getStylesheets().add(stylesheetUrl.toExternalForm());
            }

            stage.setScene(scene);
            stage.setTitle("Andrei's Coffee App - Reviews");
            stage.centerOnScreen();
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Could not load the reviews interface.");
        }
    }

    /**
     * triggers the opening of the game window
     *
     * @param event the action event triggered by the game button
     */
    // opens the snake game window
    @FXML
    public void onOpenGame(ActionEvent event) {
        try {
            URL resourceUrl = getClass().getResource("/client-game-view.fxml");
            FXMLLoader loader = new FXMLLoader(resourceUrl);
            Parent root = loader.load();

            ClientGameController gameController = loader.getController();
            gameController.setLoggedInUser(currentUser);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root, 1000, 700);

            URL stylesheetUrl = getClass().getResource("/style.css");
            if (stylesheetUrl != null) {
                scene.getStylesheets().add(stylesheetUrl.toExternalForm());
            }

            stage.setScene(scene);
            stage.setTitle("Andrei's Coffee App - Coffee Snake");
            stage.centerOnScreen();
            stage.show();

            // give focus to the game window so keyboard arrows work instantly
            root.requestFocus();

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Could not load the game interface.");
        }
    }

    /**
     * closes the current dashboard and returns to the login screen
     *
     * @param event the action event triggered by the logout button
     */
    @FXML
    public void onLogout(ActionEvent event) {
        try {
            URL resourceUrl = getClass().getResource("/login-view.fxml");
            if (resourceUrl == null) {
                System.err.println("Error: Could not find /login-view.fxml");
                return;
            }

            FXMLLoader loader = new FXMLLoader(resourceUrl);
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root, 800, 600);

            URL stylesheetUrl = getClass().getResource("/style.css");
            if (stylesheetUrl != null) {
                scene.getStylesheets().add(stylesheetUrl.toExternalForm());
            }

            stage.setScene(scene);
            stage.setTitle("Andrei's Coffee App - Login");
            stage.centerOnScreen();
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Could not load the login interface.");
        }
    }
}