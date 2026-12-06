package com.retech.retech.controller;

import com.retech.retech.util.AlertUtil;
import com.retech.retech.util.SceneManager;
import com.retech.retech.util.Session;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;

/**
 * Main window: a fixed sidebar on the left and a content area that swaps between pages.
 * Each sidebar button stores its FXML file name in userData (set in main.fxml),
 * so one handler serves every button.
 */
public class MainController {

    @FXML
    private Button dashboardButton;
    @FXML
    private Label pageTitleLabel;
    @FXML
    private Label userLabel;
    @FXML
    private StackPane contentArea;

    private Button activeButton;

    @FXML
    private void initialize() {
        userLabel.setText("Logged in as " + Session.getCurrentUser().getFullName());
        showPage(dashboardButton);
    }

    @FXML
    private void handleNavigation(ActionEvent event) {
        showPage((Button) event.getSource());
    }

    private void showPage(Button button) {
        String fxmlFile = (String) button.getUserData();
        try {
            if (SceneManager.hasView(fxmlFile)) {
                contentArea.getChildren().setAll(SceneManager.loadView(fxmlFile));
            } else {
                Label placeholder = new Label(button.getText() + " page is not built yet.");
                placeholder.getStyleClass().add("placeholder-label");
                contentArea.getChildren().setAll(placeholder);
            }
            pageTitleLabel.setText(button.getText());
            setActive(button);
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Navigation error", "Could not open " + button.getText() + ":\n" + e.getMessage());
        }
    }

    /** Highlights the selected sidebar button and un-highlights the previous one. */
    private void setActive(Button button) {
        if (activeButton != null) {
            activeButton.getStyleClass().remove("nav-button-active");
        }
        button.getStyleClass().add("nav-button-active");
        activeButton = button;
    }

    @FXML
    private void handleLogout() {
        if (!AlertUtil.confirm("Logout", "Are you sure you want to log out?")) {
            return;
        }
        try {
            Session.clear();
            SceneManager.switchScene("login.fxml", "ReTech - Login");
        } catch (IOException e) {
            AlertUtil.showError("Logout failed", e.getMessage());
        }
    }
}
