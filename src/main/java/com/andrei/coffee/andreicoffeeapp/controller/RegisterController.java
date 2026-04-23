package com.andrei.coffee.andreicoffeeapp.controller;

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
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class RegisterController implements Initializable {

    @FXML private VBox vbox;
    @FXML private Label label;
    @FXML private Label errorLabel;
    @FXML private TextField userField;
    @FXML private PasswordField passwordField;
    @FXML private Button buttonCreate;
    @FXML private Button buttonBack;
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
     * displays a red error message on the screen
     *
     * @param message the text to be displayed
     */
    private void showError(String message) {
        errorLabel.setTextFill(Color.RED);
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    /**
     * displays a green success message on the screen
     *
     * @param message the text to be displayed
     */
    private void showSuccess(String message) {
        errorLabel.setTextFill(Color.web("#4cd137"));
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    /**
     * hides the message label from the screen
     */
    private void hideMessage() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    /**
     * validates input and processes the account creation request
     *
     * @param event the action event triggered by the register button
     */
    @FXML
    public void onRegisterAccount(ActionEvent event) {
        String username = userField.getText();
        String password = passwordField.getText();

        if (username.trim().isEmpty() || password.trim().isEmpty()) {
            showError("Fields cannot be empty!");
            return;
        }

        if (username.contains(" ") || password.contains(" ")) {
            showError("Username and password cannot contain spaces!");
            return;
        }

        if (!username.contains("@")) {
            showError("Username must be a valid email containing '@'!");
            return;
        }

        if (!password.matches("^(?=.*[0-9])(?=.*[A-Z]).{6,}$")) {
            showError("Password must have min 6 chars, 1 uppercase and 1 number!");
            return;
        }

        try {
            UserService userService = AppContext.getInstance().getUserService();
            userService.registerNewUser(username, password, UserRole.CLIENT);
            showSuccess("Account created successfully!");
            userField.clear();
            passwordField.clear();

        } catch (ValidationException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Database error. The username might already be taken.");
        }
    }

    /**
     * loads the login view
     *
     * @param event the action event triggered by the back button
     */
    @FXML
    public void onBackLogin(ActionEvent event) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/login-view.fxml"));
            Parent newRoot = fxmlLoader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(newRoot, 800, 600));

        } catch (IOException ex) {
            ex.printStackTrace();
            showError("Could not load the login screen.");
        }
    }
}