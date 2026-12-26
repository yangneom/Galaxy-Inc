package com.galaxyinc.ui;

import com.galaxyinc.Services;
import com.galaxyinc.model.Role;
import com.galaxyinc.model.User;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

class AccountsView extends VBox {
    AccountsView(Services services, User user) {
        TableView<User> table = Ui.table("No accounts.");
        Ui.column(table, "Username", 180, User::username);
        Ui.column(table, "Full name", 240, User::fullName);
        Ui.column(table, "Role", 120, User::role);
        Ui.column(table, "Active", 80, u -> u.active() ? "Yes" : "No");
        Runnable refresh = () -> table.getItems().setAll(services.auth.accounts(user));

        TextField fullName = new TextField();
        TextField username = new TextField();
        PasswordField password = new PasswordField();
        ComboBox<Role> role = new ComboBox<>();
        role.getItems().setAll(Role.ADMIN, Role.STAFF);
        role.setValue(Role.STAFF);

        getChildren().add(Ui.page("Accounts", table,
                Ui.row(Ui.form("Full name", fullName, "Username", username), Ui.form("Password", password, "Role", role)),
                Ui.row(Ui.button("Create account", () -> {
                    services.auth.createAccount(user, username.getText(), fullName.getText(), password.getText(), role.getValue());
                    password.clear();
                    refresh.run();
                }), Ui.secondary("Activate or deactivate", () -> {
                    User target = Ui.selected(table);
                    services.auth.setActive(user, target, !target.active());
                    refresh.run();
                }))));
        VBox.setVgrow(getChildren().get(0), Priority.ALWAYS);
        refresh.run();
    }
}
