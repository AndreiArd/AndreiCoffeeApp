package com.andrei.coffee.andreicoffeeapp.controller;

import com.andrei.coffee.andreicoffeeapp.domain.ActivityLog;
import com.andrei.coffee.andreicoffeeapp.domain.User;
import com.andrei.coffee.andreicoffeeapp.repository.ActivityLogDbRepository;
import com.andrei.coffee.andreicoffeeapp.utils.AppContext;
import com.andrei.coffee.andreicoffeeapp.utils.animation.ParticleBackground;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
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
import javafx.scene.control.ListView;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class AdminController implements Initializable {

    @FXML private Canvas backgroundCanvas;
    @FXML private Label loggedInUserLabel;
    @FXML private ListView<String> notificationsList;

    private int lastProcessedLogId = 0;
    private ActivityLogDbRepository logRepository;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // start the background animation
        Platform.runLater(() -> {
            ParticleBackground animation = new ParticleBackground(backgroundCanvas);
            animation.start();
        });

        // start checking the database for new notifications
        setupCentralizedPolling();
    }

    // sets the username text in the top corner
    public void setLoggedInUser(User user) {
        if (user != null) {
            loggedInUserLabel.setText("Logged in as: " + user.getUsername());
        }
    }

    // checks the database every 5 seconds for new activity logs
    private void setupCentralizedPolling() {
        logRepository = new ActivityLogDbRepository();

        Timeline centralizedTimeline = new Timeline(new KeyFrame(Duration.seconds(5), event -> {
            try {
                // get only the logs we haven't seen yet
                List<ActivityLog> newLogs = logRepository.findAllAfterId(lastProcessedLogId);

                for (ActivityLog log : newLogs) {
                    processNotification(log);
                    lastProcessedLogId = log.getId(); // update the id so we don't read it again
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }));

        centralizedTimeline.setCycleCount(Animation.INDEFINITE); // loop forever
        centralizedTimeline.play();
    }

    // adds the new notification to the list and tells other windows to update
    private void processNotification(ActivityLog log) {
        String type = log.getEventType();

        // update the visual list on the screen
        Platform.runLater(() -> {
            notificationsList.getItems().add(0, "[" + type + "] " + log.getMessage());

            // keep the list from getting too big
            if (notificationsList.getItems().size() > 100) {
                notificationsList.getItems().remove(100);
            }
        });


        // send a signal to other open windows so they can refresh their tables
        if (type.equals("ORDER_PLACED")) {
            if (AppContext.getInstance().getOrderService() != null) {
                AppContext.getInstance().getOrderService().triggerInternalRefresh();
            }
        } else if (type.equals("REVIEW_ADDED")) {
            if (AppContext.getInstance().getReviewService() != null) {
                AppContext.getInstance().getReviewService().triggerInternalRefresh();
            }
        } else if (type.equals("GAMEPLAY_NEW_SCORE")) {
            if (AppContext.getInstance().getGameplayService() != null) {
                AppContext.getInstance().getGameplayService().triggerInternalRefresh();
            }
        }
    }

    // helper method to open a new separate window
    private void openSecondaryWindow(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onOpenOrders(ActionEvent event) {
        openSecondaryWindow("/orders-view.fxml", "Manage Live Orders");
    }

    @FXML
    public void onManageProducts(ActionEvent event) {
        openSecondaryWindow("/products-view.fxml", "Manage Products");
    }

    @FXML
    public void onManageCategories(ActionEvent event) {
        openSecondaryWindow("/categories-view.fxml", "Manage Categories");
    }

    @FXML
    public void onManageReviews(ActionEvent event) {
        openSecondaryWindow("/reviews-view.fxml", "View Reviews");
    }

    @FXML
    public void onManageGameplays(ActionEvent event) {
        openSecondaryWindow("/gameplays-view.fxml", "Manage Gameplays");
    }

    @FXML
    public void onCreateAdminAccount(ActionEvent event) {
        openSecondaryWindow("/register-admin-view.fxml", "Register New Administrator");
    }

    // goes back to the login screen
    @FXML
    public void onSignOut(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login-view.fxml"));
            Parent root = loader.load();

            Stage loginStage = new Stage();
            loginStage.setScene(new Scene(root, 800, 600));

            URL stylesheetUrl = getClass().getResource("/style.css");
            if (stylesheetUrl != null) {
                loginStage.getScene().getStylesheets().add(stylesheetUrl.toExternalForm());
            }

            loginStage.setTitle("Andrei's Coffee");
            loginStage.show();

            Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            currentStage.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}