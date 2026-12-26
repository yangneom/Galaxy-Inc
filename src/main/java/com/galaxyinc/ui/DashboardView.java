package com.galaxyinc.ui;

import com.galaxyinc.Services;
import com.galaxyinc.model.Product;
import com.galaxyinc.model.User;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

class DashboardView extends VBox {
    DashboardView(Services services, User user) {
        HBox cards = Ui.row(
                stat("Completed sales", Ui.peso(services.orders.completedSales())),
                stat("Pending orders", String.valueOf(services.orders.pendingCount())),
                stat("Booking requests", String.valueOf(services.bookings.requestedCount())),
                stat("Low-stock items", String.valueOf(services.products.lowStockCount())));

        TableView<Product> low = Ui.table("Everything is well stocked.");
        Ui.column(low, "Product", 260, Product::name);
        Ui.column(low, "In stock", 100, Product::stock);
        Ui.column(low, "Reorder at", 100, Product::reorderLevel);
        low.getItems().setAll(services.products.search("").stream().filter(Product::isLow).toList());

        getChildren().add(Ui.page("Dashboard", cards, new Label("Restock soon"), low));
        VBox.setVgrow(getChildren().get(0), Priority.ALWAYS);
    }

    private VBox stat(String title, String value) {
        Label number = new Label(value);
        number.getStyleClass().add("stat-value");
        VBox card = new VBox(4, number, new Label(title));
        card.getStyleClass().add("card");
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }
}
