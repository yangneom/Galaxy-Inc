package com.galaxyinc.ui;

import com.galaxyinc.Services;
import com.galaxyinc.model.Role;
import com.galaxyinc.model.User;
import java.util.function.Supplier;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Side menu plus the current screen. Each role sees only its own entries. */
public class MainView extends BorderPane {
    private final VBox menu = new VBox(6);

    public MainView(Services services, User user, Runnable onSignOut) {
        Label brand = new Label("Galaxy Inc.");
        brand.getStyleClass().add("brand");
        Label who = new Label(user.fullName() + "\n" + user.role().name().toLowerCase());
        who.getStyleClass().add("who");
        menu.getStyleClass().add("sidebar");
        menu.getChildren().addAll(brand, who);

        boolean customer = user.role() == Role.CUSTOMER;
        if (!customer) {
            add("Dashboard", () -> new DashboardView(services, user));
            add("Inventory", () -> new ProductsView(services, user));
        }
        add(customer ? "Shop" : "New sale", () -> new ShopView(services, user));
        add(customer ? "My orders" : "Orders", () -> new OrdersView(services, user));
        add(customer ? "My bookings" : "Bookings", () -> new BookingsView(services, user));
        if (user.role() == Role.ADMIN) {
            add("Employees", () -> new EmployeesView(services, user));
            add("Payroll", () -> new PayrollView(services, user));
            add("Accounts", () -> new AccountsView(services, user));
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        menu.getChildren().addAll(spacer, Ui.secondary("Sign out", onSignOut));
        setLeft(menu);
        ((Button) menu.getChildren().get(2)).fire();
    }

    private void add(String title, Supplier<Node> screen) {
        Button button = new Button(title);
        button.getStyleClass().add("menu-item");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(event -> Ui.attempt(() -> {
            setCenter(screen.get());
            menu.getChildren().forEach(node -> node.getStyleClass().remove("current"));
            button.getStyleClass().add("current");
        }));
        menu.getChildren().add(button);
    }
}
