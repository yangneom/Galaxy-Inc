package com.galaxyinc.ui;

import com.galaxyinc.Services;
import com.galaxyinc.model.User;
import java.util.function.Consumer;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Sign in, customer registration, and first-time administrator setup. */
public class LoginView extends StackPane {
    private final Services services;
    private final Consumer<User> onSignIn;

    public LoginView(Services services, Consumer<User> onSignIn) {
        this.services = services;
        this.onSignIn = onSignIn;
        getStyleClass().add("login");
        if (services.auth.needsFirstAdmin()) {
            showRegistration(true);
        } else {
            showSignIn();
        }
    }

    private void showSignIn() {
        TextField username = new TextField();
        PasswordField password = new PasswordField();
        Button signIn = Ui.button("Sign in", () -> onSignIn.accept(services.auth.signIn(username.getText(), password.getText())));
        signIn.setDefaultButton(true);
        Hyperlink register = new Hyperlink("New customer? Create an account");
        register.setOnAction(event -> showRegistration(false));
        card("Sign in", Ui.form("Username", username, "Password", password), signIn, register);
    }

    private void showRegistration(boolean firstAdmin) {
        TextField fullName = new TextField();
        TextField username = new TextField();
        PasswordField password = new PasswordField();
        Button create = Ui.button("Create account", () -> {
            if (firstAdmin) {
                services.auth.createFirstAdmin(username.getText(), fullName.getText(), password.getText());
            } else {
                services.auth.registerCustomer(username.getText(), fullName.getText(), password.getText());
            }
            onSignIn.accept(services.auth.signIn(username.getText(), password.getText()));
        });
        create.setDefaultButton(true);
        Hyperlink back = new Hyperlink("Back to sign in");
        back.setOnAction(event -> showSignIn());
        back.setVisible(!firstAdmin);
        card(firstAdmin ? "Set up the administrator" : "Create a customer account",
                Ui.form("Full name", fullName, "Username", username, "Password", password), create, back);
    }

    private void card(String title, javafx.scene.Node... content) {
        Label brand = new Label("Galaxy Inc.");
        brand.getStyleClass().add("brand");
        VBox card = new VBox(14, brand, Ui.heading(title));
        card.getChildren().addAll(content);
        card.getStyleClass().add("card");
        card.setMaxSize(380, VBox.USE_PREF_SIZE);
        getChildren().setAll(card);
    }
}
