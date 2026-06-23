package com.elevate.tracker;

import com.elevate.tracker.database.DatabaseManager;
import com.elevate.tracker.ui.MainLayout;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Initialize SQLite DB
        DatabaseManager.initializeDatabase();

        MainLayout mainLayout = new MainLayout();
        Scene scene = new Scene(mainLayout, 1100, 700);

        // Apply dark theme CSS
        String cssPath = getClass().getResource("/style.css").toExternalForm();
        scene.getStylesheets().add(cssPath);

        primaryStage.setTitle("Elevate - Personal Expense Tracker");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
