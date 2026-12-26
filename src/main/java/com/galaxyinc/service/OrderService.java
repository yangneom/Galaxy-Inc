package com.galaxyinc.service;

import com.galaxyinc.db.Database;
import com.galaxyinc.model.CartLine;
import com.galaxyinc.model.Order;
import com.galaxyinc.model.Role;
import com.galaxyinc.model.User;
import java.math.BigDecimal;
import java.util.List;

public class OrderService {
    private final Database db;

    public OrderService(Database db) {
        this.db = db;
    }

    /**
     * Saves an order and takes the items out of stock in one transaction.
     * Customer orders start as pending; a staff counter sale is completed at once.
     */
    public int place(User actor, String walkInName, List<CartLine> cart) {
        Access.require(actor, Role.ADMIN, Role.STAFF, Role.CUSTOMER);
        if (cart.isEmpty()) {
            throw new ValidationException("Add at least one item.");
        }
        boolean customer = actor.role() == Role.CUSTOMER;
        String name = customer ? actor.fullName() : Validation.text(walkInName, "Customer name", 100);

        return db.transaction(connection -> {
            int orderId = Database.insert(connection,
                    "INSERT INTO orders (customer_id, customer_name, status, total) VALUES (?, ?, ?, 0)",
                    customer ? actor.id() : null, name, customer ? "PENDING" : "COMPLETED");
            BigDecimal total = BigDecimal.ZERO;
            for (CartLine line : cart) {
                if (line.quantity() <= 0) {
                    throw new ValidationException("Quantity must be at least 1.");
                }
                // The condition stops two sales from taking the same last items.
                int updated = Database.update(connection,
                        "UPDATE products SET stock = stock - ? WHERE id = ? AND active AND stock >= ?",
                        line.quantity(), line.product().id(), line.quantity());
                if (updated == 0) {
                    throw new ValidationException("Not enough stock for " + line.product().name() + ".");
                }
                // The price is read from the database, not from the screen.
                BigDecimal price = Database.query(connection, "SELECT price FROM products WHERE id = ?",
                        row -> row.getBigDecimal(1), line.product().id()).get(0);
                Database.update(connection,
                        "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)",
                        orderId, line.product().id(), line.quantity(), price);
                total = total.add(price.multiply(BigDecimal.valueOf(line.quantity())));
            }
            Database.update(connection, "UPDATE orders SET total = ? WHERE id = ?", total, orderId);
            return orderId;
        });
    }

    /** Customers see their own orders; staff and admins see all. */
    public List<Order> list(User actor) {
        String sql = "SELECT o.*, (SELECT GROUP_CONCAT(CONCAT(i.quantity, ' x ', p.name) SEPARATOR ', ') "
                + "FROM order_items i JOIN products p ON p.id = i.product_id WHERE i.order_id = o.id) AS items "
                + "FROM orders o " + (actor.role() == Role.CUSTOMER ? "WHERE o.customer_id = ? " : "") + "ORDER BY o.id DESC";
        Object[] values = actor.role() == Role.CUSTOMER ? new Object[] {actor.id()} : new Object[0];
        return db.query(sql, row -> new Order(row.getInt("id"), row.getString("customer_name"), row.getString("status"),
                row.getBigDecimal("total"), row.getTimestamp("created_at").toLocalDateTime(), row.getString("items")), values);
    }

    public void complete(User actor, int orderId) {
        Access.require(actor, Role.ADMIN, Role.STAFF);
        if (db.update("UPDATE orders SET status = 'COMPLETED' WHERE id = ? AND status = 'PENDING'", orderId) == 0) {
            throw new ValidationException("Only pending orders can be completed.");
        }
    }

    /** Cancels a pending order and returns its items to stock. */
    public void cancel(User actor, int orderId) {
        db.transaction(connection -> {
            String own = actor.role() == Role.CUSTOMER ? " AND customer_id = " + actor.id() : "";
            if (Database.update(connection,
                    "UPDATE orders SET status = 'CANCELLED' WHERE id = ? AND status = 'PENDING'" + own, orderId) == 0) {
                throw new ValidationException("Only your pending orders can be cancelled.");
            }
            Database.update(connection, "UPDATE products p JOIN order_items i ON i.product_id = p.id "
                    + "SET p.stock = p.stock + i.quantity WHERE i.order_id = ?", orderId);
            return null;
        });
    }

    public BigDecimal completedSales() {
        return db.sum("SELECT COALESCE(SUM(total), 0) FROM orders WHERE status = 'COMPLETED'");
    }

    public int pendingCount() {
        return db.count("SELECT COUNT(*) FROM orders WHERE status = 'PENDING'");
    }
}
