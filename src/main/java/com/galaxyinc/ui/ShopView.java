package com.galaxyinc.ui;

import com.galaxyinc.Services;
import com.galaxyinc.model.CartLine;
import com.galaxyinc.model.Product;
import com.galaxyinc.model.Role;
import com.galaxyinc.model.User;
import com.galaxyinc.service.Validation;
import com.galaxyinc.service.ValidationException;
import java.math.BigDecimal;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Online ordering for customers, and the counter sale screen for staff. */
class ShopView extends VBox {
    private final TableView<Product> products = Ui.table("No products available.");
    private final TableView<CartLine> cart = Ui.table("The cart is empty.");
    private final Label total = new Label();

    ShopView(Services services, User user) {
        boolean customer = user.role() == Role.CUSTOMER;
        Ui.column(products, "Product", 240, Product::name);
        Ui.column(products, "Price", 100, p -> Ui.peso(p.price()));
        Ui.column(products, "Available", 90, Product::stock);
        Ui.column(cart, "Item", 240, line -> line.product().name());
        Ui.column(cart, "Qty", 60, CartLine::quantity);
        Ui.column(cart, "Subtotal", 120, line -> Ui.peso(line.subtotal()));
        total.getStyleClass().add("stat-value");

        TextField quantity = new TextField("1");
        quantity.setPrefColumnCount(4);
        TextField walkIn = new TextField("Walk-in");

        javafx.scene.Node add = Ui.button("Add to cart", () -> {
            Product product = Ui.selected(products);
            int wanted = Validation.wholeNumber(quantity.getText(), "Quantity");
            int already = cart.getItems().stream().filter(l -> l.product().id() == product.id())
                    .mapToInt(CartLine::quantity).sum();
            if (wanted < 1 || already + wanted > product.stock()) {
                throw new ValidationException("Choose a quantity between 1 and the available stock.");
            }
            cart.getItems().removeIf(l -> l.product().id() == product.id());
            cart.getItems().add(new CartLine(product, already + wanted));
            updateTotal();
        });
        javafx.scene.Node checkout = Ui.button(customer ? "Place order" : "Complete sale", () -> {
            int id = services.orders.place(user, walkIn.getText(), cart.getItems());
            cart.getItems().clear();
            updateTotal();
            products.getItems().setAll(services.products.search(""));
            Ui.info("Order #" + id + " saved.");
        });

        VBox page = Ui.page(customer ? "Shop" : "New sale", products,
                Ui.row(new Label("Quantity"), quantity, add), cart,
                Ui.row(total, checkout, Ui.secondary("Clear cart", () -> {
                    cart.getItems().clear();
                    updateTotal();
                })));
        if (!customer) {
            page.getChildren().add(page.getChildren().size() - 1, Ui.row(new Label("Customer name"), walkIn));
        }
        getChildren().add(page);
        VBox.setVgrow(page, Priority.ALWAYS);
        products.getItems().setAll(services.products.search(""));
        updateTotal();
    }

    private void updateTotal() {
        total.setText("Total " + Ui.peso(cart.getItems().stream().map(CartLine::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add)));
    }
}
