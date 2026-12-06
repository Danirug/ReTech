package com.retech.retech.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Loads FXML views and switches the primary stage between the login and main screens.
 */
public final class SceneManager {

    private static final String VIEW_PATH = "/com/retech/retech/view/";
    private static final String STYLESHEET = "/com/retech/retech/css/style.css";

    private static Stage primaryStage;

    private SceneManager() {
    }

    public static void init(Stage stage) {
        primaryStage = stage;
    }

    /** Replaces the whole window content with the given FXML file, e.g. "login.fxml". */
    public static void switchScene(String fxmlFile, String title) throws IOException {
        Scene scene = new Scene(loadView(fxmlFile));
        applyStylesheet(scene);
        primaryStage.setTitle(title);
        primaryStage.setScene(scene);
        primaryStage.sizeToScene();
        primaryStage.centerOnScreen();
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static String stylesheetUrl() {
        return SceneManager.class.getResource(STYLESHEET).toExternalForm();
    }

    public static void applyStylesheet(Scene scene) {
        scene.getStylesheets().add(stylesheetUrl());
    }

    /** Creates a loader for a view, for when the caller needs the controller object (e.g. to pass data). */
    public static FXMLLoader createLoader(String fxmlFile) throws IOException {
        URL url = SceneManager.class.getResource(VIEW_PATH + fxmlFile);
        if (url == null) {
            throw new IOException("View not found: " + fxmlFile);
        }
        return new FXMLLoader(url);
    }

    public static boolean hasView(String fxmlFile) {
        return SceneManager.class.getResource(VIEW_PATH + fxmlFile) != null;
    }

    public static Parent loadView(String fxmlFile) throws IOException {
        return createLoader(fxmlFile).load();
    }
}
