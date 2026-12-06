package com.retech.retech;

import com.retech.retech.util.DatabaseInitializer;
import com.retech.retech.util.FontLoader;
import com.retech.retech.util.SceneManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * Application entry point: prepares the database, then shows the login screen.
 */
public class ReTechApplication extends Application {

    @Override
    public void start(Stage stage) {
        try {
            FontLoader.load();
            DatabaseInitializer.initialize();
            SceneManager.init(stage);
            SceneManager.switchScene("login.fxml", "ReTech - Login");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "ReTech could not start:\n" + e.getMessage());
            alert.setHeaderText("Startup failed");
            alert.showAndWait();
            Platform.exit();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
