package com.andrei.coffee.andreicoffeeapp.controller;

import com.andrei.coffee.andreicoffeeapp.domain.dto.GameplayDTO;
import com.andrei.coffee.andreicoffeeapp.service.GameplayService;
import com.andrei.coffee.andreicoffeeapp.utils.AppContext;
import com.andrei.coffee.andreicoffeeapp.utils.events.Event;
import com.andrei.coffee.andreicoffeeapp.utils.observer.Observer;
import javafx.application.Platform;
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

public class AdminGameplaysController implements Initializable, Observer<Event> {

    @FXML private TableView<GameplayDTO> gameplaysTable;
    @FXML private TableColumn<GameplayDTO, Integer> idColumn;
    @FXML private TableColumn<GameplayDTO, String> usernameColumn;
    @FXML private TableColumn<GameplayDTO, String> gameColumn;
    @FXML private TableColumn<GameplayDTO, Integer> pointsColumn;

    private GameplayService gameplayService;
    private ObservableList<GameplayDTO> gameplaysObservableList;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        gameplayService = AppContext.getInstance().getGameplayService();
        gameplaysObservableList = FXCollections.observableArrayList();

        // subscribe this window to listen for new gameplays
        gameplayService.addObserver(this);

        // set up columns mapping to GameplayDTO properties
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        gameColumn.setCellValueFactory(new PropertyValueFactory<>("game"));
        pointsColumn.setCellValueFactory(new PropertyValueFactory<>("pointsEarned"));

        gameplaysTable.setItems(gameplaysObservableList);
        loadAllGameplays();
    }

    // fetches all DTOs from the database
    private void loadAllGameplays() {
        try {
            gameplaysObservableList.setAll(gameplayService.getAllGameplaysWithUsernames());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // triggered automatically when AdminController detects a new gameplay log
    @Override
    public void update(Event event) {
        Platform.runLater(() -> {
            loadAllGameplays();
        });
    }
}