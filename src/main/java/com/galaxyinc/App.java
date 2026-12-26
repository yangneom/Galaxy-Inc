package com.galaxyinc;

import com.galaxyinc.db.Database;
import com.galaxyinc.model.User;
import com.galaxyinc.ui.LoginView;
import com.galaxyinc.ui.MainView;
import com.galaxyinc.ui.Ui;
import java.io.IOException;
import java.nio.file.Path;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class App extends Application {
    private Scene scene;
    private Services services;

    @Override
    public void start(Stage stage) {
        scene = new Scene(new StackPane(), 1100, 720);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Galaxy Inc.");
        stage.setMinWidth(900);
        stage.setMinHeight(600);

        Thread.currentThread().setUncaughtExceptionHandler((thread, error) -> Ui.showError(error));
        try {
            services = new Services(Database.fromFile(Path.of("db.properties")));
            showLogin();
        } catch (IOException | RuntimeException error) {
            show(new StackPane(new Label("Could not connect. Check db.properties and that MySQL is running.")));
            error.printStackTrace();
        }
        stage.show();
    }

    private void showLogin() {
        show(new LoginView(services, this::showMain));
    }

    private void showMain(User user) {
        show(new MainView(services, user, this::showLogin));
    }

    private void show(Parent view) {
        scene.setRoot(view);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
