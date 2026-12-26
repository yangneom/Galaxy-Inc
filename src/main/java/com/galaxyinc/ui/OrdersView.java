package com.galaxyinc.ui;

import com.galaxyinc.Services;
import com.galaxyinc.model.Order;
import com.galaxyinc.model.Role;
import com.galaxyinc.model.User;
import java.time.format.DateTimeFormatter;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

class OrdersView extends VBox {
    OrdersView(Services services, User user) {
        TableView<Order> table = Ui.table("No orders yet.");
        Ui.column(table, "#", 50, Order::id);
        Ui.column(table, "Date", 140, o -> o.createdAt().format(DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm")));
        Ui.column(table, "Customer", 140, Order::customerName);
        Ui.column(table, "Items", 320, Order::items);
        Ui.column(table, "Total", 100, o -> Ui.peso(o.total()));
        Ui.column(table, "Status", 100, Order::status);
        Runnable refresh = () -> table.getItems().setAll(services.orders.list(user));

        HBox actions = Ui.row(Ui.secondary("Cancel order", () -> {
            Order order = Ui.selected(table);
            if (Ui.confirm("Cancel order #" + order.id() + "?")) {
                services.orders.cancel(user, order.id());
                refresh.run();
            }
        }));
        if (user.role() != Role.CUSTOMER) {
            actions.getChildren().add(0, Ui.button("Mark completed", () -> {
                services.orders.complete(user, Ui.selected(table).id());
                refresh.run();
            }));
        }
        getChildren().add(Ui.page(user.role() == Role.CUSTOMER ? "My orders" : "Orders", table, actions));
        VBox.setVgrow(getChildren().get(0), Priority.ALWAYS);
        refresh.run();
    }
}
