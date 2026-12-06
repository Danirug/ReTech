package com.retech.retech.controller;

import com.retech.retech.model.User;
import com.retech.retech.service.AuthService;
import com.retech.retech.util.SceneManager;
import com.retech.retech.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class LoginController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() && password.isEmpty()) {
            showError("Please enter your username and password.");
            return;
        }
        if (username.isEmpty()) {
            showError("Username is required.");
            usernameField.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            showError("Password is required.");
            passwordField.requestFocus();
            return;
        }

        try {
            Optional<User> user = authService.login(username, password);
            if (user.isEmpty()) {
                showError("Invalid username or password.");
                passwordField.clear();
                passwordField.requestFocus();
                return;
            }
            Session.setCurrentUser(user.get());
            SceneManager.switchScene("main.fxml", "ReTech - Repair & Service Center");
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
        } catch (IOException e) {
            showError("Could not open the main window: " + e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        usernameField.clear();
        passwordField.clear();
        errorLabel.setText("");
        usernameField.requestFocus();
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }
}
