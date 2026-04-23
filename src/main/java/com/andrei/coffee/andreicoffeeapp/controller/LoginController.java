package com.andrei.coffee.andreicoffeeapp.controller;

import com.andrei.coffee.andreicoffeeapp.domain.User;
import com.andrei.coffee.andreicoffeeapp.domain.UserRole;
import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;
import com.andrei.coffee.andreicoffeeapp.service.UserService;
import com.andrei.coffee.andreicoffeeapp.utils.AppContext;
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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML private VBox vbox;
    @FXML private Label label;
    @FXML private Label errorLabel;
    @FXML private TextField userField;
    @FXML private PasswordField passwordField;
    @FXML private Button buttonLogin;
    @FXML private Button buttonCreate;
    @FXML private Canvas backgroundCanvas;

    /**
     * initializes the controller and starts the background animation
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
     * shows a red error message on the screen permanently until fixed
     *
     * @param message the text to be displayed
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    /**
     * hides the error message from the screen
     */
    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    /**
     * validates input fields and processes the login request
     *
     * @param event the action event triggered by the login button
     */
    @FXML
    public void onLogin(ActionEvent event) {
        String username = userField.getText();
        String password = passwordField.getText();

        if (username.trim().isEmpty() || password.trim().isEmpty()) {
            showError("Please fill in both fields!");
            return;
        }

        try {
            UserService userService = AppContext.getInstance().getUserService();
            User loggedUser = userService.login(username, password);
            hideError();

            loadMainScreen(loggedUser, event);

        } catch (ValidationException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Database connection error. Try again later.");
        }
    }

    /**
     * loads the main application screen based on the user role and closes the login window
     *
     * @param user the authenticated user object
     * @param event the action event used to retrieve the current window
     */
    private void loadMainScreen(User user, ActionEvent event) {
        try {
            String fxmlPath;
            boolean isAdmin = user.getRole() == UserRole.ADMIN;

            if (isAdmin) {
                fxmlPath = "/admin-view.fxml";
            } else {
                fxmlPath = "/client-dashboard-view.fxml";
            }

            URL resourceUrl = getClass().getResource(fxmlPath);
            if (resourceUrl == null) {
                showError("Error: Could not find " + fxmlPath);
                return;
            }

            FXMLLoader loader = new FXMLLoader(resourceUrl);
            Parent root = loader.load();

            if (!isAdmin) {
                ClientController clientController = loader.getController();
                clientController.setLoggedInUser(user);
            }

            Stage newStage = new Stage();
            Scene scene = new Scene(root);

            URL stylesheetUrl = getClass().getResource("/style.css");
            if (stylesheetUrl != null) {
                scene.getStylesheets().add(stylesheetUrl.toExternalForm());
            }

            newStage.setScene(scene);
            newStage.setTitle(isAdmin ? "Andrei's Coffee App - Admin Panel" : "Andrei's Coffee App - Client Dashboard");
            newStage.centerOnScreen();
            newStage.show();

            Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            currentStage.close();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Could not load the main interface.");
        }
    }

    /**
     * instantly switches to the registration screen
     *
     * @param event the action event triggered by the create account button
     */
    @FXML
    public void onCreateAccount(ActionEvent event) {
        try {
            URL resourceUrl = getClass().getResource("/register-view.fxml");
            if (resourceUrl == null) {
                showError("Error: Could not find /register-view.fxml");
                return;
            }

            FXMLLoader fxmlLoader = new FXMLLoader(resourceUrl);
            Parent newRoot = fxmlLoader.load();

            Scene scene = new Scene(newRoot, 800, 600);
            URL stylesheetUrl = getClass().getResource("/style.css");
            if (stylesheetUrl != null) {
                scene.getStylesheets().add(stylesheetUrl.toExternalForm());
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Andrei's Coffee App - Register");

        } catch (IOException ex) {
            ex.printStackTrace();
            showError("Could not load the register screen.");
        }
    }
}