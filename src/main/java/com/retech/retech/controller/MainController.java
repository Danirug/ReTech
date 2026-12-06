package com.retech.retech.controller;

import com.retech.retech.util.SceneManager;
import com.retech.retech.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.io.IOException;

/**
 * Main window shown after login. The sidebar and page navigation are added in step 2.
 */
public class MainController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private void initialize() {
        welcomeLabel.setText("Welcome, " + Session.getCurrentUser().getFullName());
    }

    @FXML
    private void handleLogout() throws IOException {
        Session.clear();
        SceneManager.switchScene("login.fxml", "ReTech - Login");
    }
}
