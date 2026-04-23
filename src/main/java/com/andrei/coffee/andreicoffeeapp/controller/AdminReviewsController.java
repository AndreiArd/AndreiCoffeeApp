package com.andrei.coffee.andreicoffeeapp.controller;

import com.andrei.coffee.andreicoffeeapp.domain.dto.ReviewDTO;
import com.andrei.coffee.andreicoffeeapp.service.ReviewService;
import com.andrei.coffee.andreicoffeeapp.utils.AppContext;
import com.andrei.coffee.andreicoffeeapp.utils.events.Event;
import com.andrei.coffee.andreicoffeeapp.utils.observer.Observer;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class AdminReviewsController implements Initializable, Observer<Event> {

    @FXML private TableView<ReviewDTO> reviewsTable;
    @FXML private TableColumn<ReviewDTO, Integer> idColumn;
    @FXML private TableColumn<ReviewDTO, String> usernameColumn; // <--- Changed!
    @FXML private TableColumn<ReviewDTO, String> starsColumn;
    @FXML private TableColumn<ReviewDTO, String> messageColumn;

    private ReviewService reviewService;
    private ObservableList<ReviewDTO> reviewsObservableList;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        reviewService = AppContext.getInstance().getReviewService();
        reviewsObservableList = FXCollections.observableArrayList();

        // subscribe this window to listen for new reviews
        reviewService.addObserver(this);

        // set up the columns using DTO property names
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username")); // <--- Changed!
        messageColumn.setCellValueFactory(new PropertyValueFactory<>("message"));

        // format stars nicely
        starsColumn.setCellValueFactory(cellData -> {
            int stars = cellData.getValue().getStars();
            return new SimpleStringProperty(stars + " * ");
        });

        reviewsTable.setItems(reviewsObservableList);
        loadAllReviews();
    }

    // fetches all DTOs from the database
    private void loadAllReviews() {
        try {
            reviewsObservableList.setAll(reviewService.getAllReviewsWithUsernames()); // <--- Changed!
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // triggered automatically when AdminController detects a new review
    @Override
    public void update(Event event) {
        Platform.runLater(() -> {
            loadAllReviews();
        });
    }
}