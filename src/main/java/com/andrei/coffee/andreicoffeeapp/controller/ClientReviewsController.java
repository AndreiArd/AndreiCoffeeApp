package com.andrei.coffee.andreicoffeeapp.controller;

import com.andrei.coffee.andreicoffeeapp.domain.Review;
import com.andrei.coffee.andreicoffeeapp.domain.User;
import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;
import com.andrei.coffee.andreicoffeeapp.service.ReviewService;
import com.andrei.coffee.andreicoffeeapp.utils.AppContext;
import com.andrei.coffee.andreicoffeeapp.utils.animation.ParticleBackground;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class ClientReviewsController implements Initializable {

    @FXML private Canvas backgroundCanvas;

    @FXML private Label usernameLabel;
    @FXML private Label pointsLabel;
    @FXML private Label highscoreLabel;

    @FXML private TableView<Review> reviewsTable;
    @FXML private TableColumn<Review, String> starsColumn;
    @FXML private TableColumn<Review, String> messageColumn;

    @FXML private ComboBox<Integer> starsComboBox;
    @FXML private TextArea messageArea;
    @FXML private Label feedbackLabel;

    private User currentUser;
    private ReviewService reviewService;
    private ObservableList<Review> reviewsObservableList;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // start background effect
        Platform.runLater(() -> {
            ParticleBackground animation = new ParticleBackground(backgroundCanvas);
            animation.start();
        });

        reviewService = AppContext.getInstance().getReviewService();
        reviewsObservableList = FXCollections.observableArrayList();

        // format the stars column to look nice
        starsColumn.setCellValueFactory(cellData -> {
            int stars = cellData.getValue().getStars();
            return new SimpleStringProperty(stars + " * ");
        });

        messageColumn.setCellValueFactory(new PropertyValueFactory<>("message"));
        reviewsTable.setItems(reviewsObservableList);

        // fill the combo box with options 1 to 5
        starsComboBox.setItems(FXCollections.observableArrayList(5, 4, 3, 2, 1));
        starsComboBox.getSelectionModel().selectFirst();

        loadAllReviews();
    }

    // load user info into the top header
    public void setLoggedInUser(User user) {
        this.currentUser = user;
        if (currentUser != null) {
            usernameLabel.setText(currentUser.getUsername());
            pointsLabel.setText(String.valueOf(currentUser.getLoyaltyPointsBalance()));
            highscoreLabel.setText(String.valueOf(currentUser.getHighscore()));
        }
    }

    // fetch reviews from db and show them in the table
    private void loadAllReviews() {
        try {
            reviewsObservableList.setAll(reviewService.getReviewsSortedByStars());
        } catch (SQLException e) {
            showFeedback("failed to load reviews from database.", true);
        }
    }

    // show text messages on the screen
    private void showFeedback(String message, boolean isError) {
        feedbackLabel.setTextFill(isError ? Color.RED : Color.web("#4cd137"));
        feedbackLabel.setText(message);
        feedbackLabel.setVisible(true);
        feedbackLabel.setManaged(true);
    }

    // saves the review when the button is clicked
    @FXML
    public void onSubmitReview(ActionEvent event) {
        Integer selectedStars = starsComboBox.getValue();
        String message = messageArea.getText();

        if (selectedStars == null || message == null || message.trim().isEmpty()) {
            showFeedback("please write a message and select the stars.", true);
            return;
        }

        try {
            // save it using the service
            reviewService.addReview(currentUser.getId(), selectedStars, message);

            // clear the form
            messageArea.clear();
            starsComboBox.getSelectionModel().selectFirst();

            showFeedback("thank you for your review!", false);

            // reload the table to show the new review
            loadAllReviews();

        } catch (ValidationException e) {
            showFeedback(e.getMessage(), true);
        } catch (SQLException e) {
            e.printStackTrace();
            showFeedback("database error. try again later.", true);
        }
    }

    // return to the main dashboard
    @FXML
    public void onBackToDashboard(ActionEvent event) {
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

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Andrei's Coffee App - Client Dashboard");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showFeedback("failed to load dashboard.", true);
        }
    }
}