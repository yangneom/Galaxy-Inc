package com.galaxyinc.ui;

import com.galaxyinc.Services;
import com.galaxyinc.model.Product;
import com.galaxyinc.model.Role;
import com.galaxyinc.model.User;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

class ProductsView extends VBox {
    private final Services services;
    private final TableView<Product> table = Ui.table("No products found.");
    private final TextField search = new TextField();
    private final TextField name = new TextField();
    private final TextField category = new TextField();
    private final TextField price = new TextField();
    private final TextField stock = new TextField();
    private final TextField reorder = new TextField("5");

    ProductsView(Services services, User user) {
        this.services = services;
        Ui.column(table, "Product", 240, Product::name);
        Ui.column(table, "Category", 140, Product::category);
        Ui.column(table, "Price", 100, p -> Ui.peso(p.price()));
        Ui.column(table, "Stock", 80, p -> p.stock() + (p.isLow() ? " (low)" : ""));
        table.getSelectionModel().selectedItemProperty().addListener((list, old, product) -> fill(product));

        search.setPromptText("Search name or category");
        search.textProperty().addListener((value, old, term) -> Ui.attempt(this::refresh));

        javafx.scene.control.Button remove = Ui.secondary("Remove", () -> {
            Product product = Ui.selected(table);
            if (Ui.confirm("Remove " + product.name() + " from the catalogue?")) {
                services.products.remove(user, product.id());
                refresh();
            }
        });
        remove.setVisible(user.role() == Role.ADMIN);

        getChildren().add(Ui.page("Inventory", search, table,
                Ui.row(Ui.form("Name", name, "Category", category, "Price", price),
                        Ui.form("Stock", stock, "Reorder at", reorder)),
                Ui.row(Ui.button("Add as new", () -> save(user, null)),
                        Ui.button("Save changes", () -> save(user, Ui.selected(table).id())),
                        remove)));
        VBox.setVgrow(getChildren().get(0), Priority.ALWAYS);
        refresh();
    }

    private void save(User user, Integer id) {
        services.products.save(user, id, name.getText(), category.getText(), price.getText(), stock.getText(), reorder.getText());
        refresh();
    }

    private void fill(Product product) {
        if (product != null) {
            name.setText(product.name());
            category.setText(product.category());
            price.setText(product.price().toPlainString());
            stock.setText(String.valueOf(product.stock()));
            reorder.setText(String.valueOf(product.reorderLevel()));
        }
    }

    private void refresh() {
        table.getItems().setAll(services.products.search(search.getText()));
    }
}
