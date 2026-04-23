package com.andrei.coffee.andreicoffeeapp.controller;

import com.andrei.coffee.andreicoffeeapp.domain.UserRole;
import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;
import com.andrei.coffee.andreicoffeeapp.service.UserService;
import com.andrei.coffee.andreicoffeeapp.utils.AppContext;
import com.andrei.coffee.andreicoffeeapp.utils.animation.ParticleBackground;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class RegisterAdminController implements Initializable {

    @FXML private Canvas backgroundCanvas;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label messageLabel;

    private UserService userService;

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

        userService = AppContext.getInstance().getUserService();
    }

    /**
     * displays a colored message on the screen
     *
     * @param message the text to be displayed
     * @param isError boolean flag to determine the message color
     */
    private void showMessage(String message, boolean isError) {
        if (isError) {
            messageLabel.setTextFill(Color.RED);
        } else {
            messageLabel.setTextFill(Color.web("#4cd137"));
        }
        messageLabel.setText(message);
        messageLabel.setVisible(true);
        messageLabel.setManaged(true);
    }

    /**
     * reads inputs, validates matching passwords, and attempts to register the admin
     *
     * @param event the action event triggered by the register button
     */
    @FXML
    public void onRegisterAdmin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (password == null || !password.equals(confirmPassword)) {
            showMessage("passwords do not match.", true);
            return;
        }

        try {
            // passes UserRole.ADMIN to the service
            userService.registerNewUser(username, password, UserRole.ADMIN);

            showMessage("administrator account created successfully.", false);

            // clears fields after success
            usernameField.clear();
            passwordField.clear();
            confirmPasswordField.clear();

        } catch (ValidationException e) {
            showMessage(e.getMessage(), true);
        } catch (SQLException e) {
            e.printStackTrace();
            showMessage("database error occurred.", true);
        }
    }

    /**
     * closes the current window
     *
     * @param event the action event triggered by the cancel button
     */
    @FXML
    public void onCancel(ActionEvent event) {
        Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        currentStage.close();
    }
}