package com.galaxyinc.service;

import com.galaxyinc.db.DataException;
import com.galaxyinc.db.Database;
import com.galaxyinc.model.Product;
import com.galaxyinc.model.Role;
import com.galaxyinc.model.User;
import java.math.BigDecimal;
import java.util.List;

public class ProductService {
    private final Database db;

    public ProductService(Database db) {
        this.db = db;
    }

    public List<Product> search(String term) {
        String like = "%" + term.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
        return db.query("SELECT * FROM products WHERE active AND (name LIKE ? OR category LIKE ?) ORDER BY name",
                row -> new Product(row.getInt("id"), row.getString("name"), row.getString("category"),
                        row.getBigDecimal("price"), row.getInt("stock"), row.getInt("reorder_level")),
                like, like);
    }

    /** Adds a product when id is null, otherwise updates it. */
    public void save(User actor, Integer id, String name, String category, String price, String stock, String reorderLevel) {
        Access.require(actor, Role.ADMIN, Role.STAFF);
        String cleanName = Validation.text(name, "Name", 80);
        String cleanCategory = Validation.text(category, "Category", 40);
        BigDecimal cleanPrice = Validation.amount(price, "Price", false);
        int cleanStock = Validation.wholeNumber(stock, "Stock");
        int cleanReorder = Validation.wholeNumber(reorderLevel, "Reorder level");
        try {
            if (id == null) {
                db.update("INSERT INTO products (name, category, price, stock, reorder_level) VALUES (?, ?, ?, ?, ?)",
                        cleanName, cleanCategory, cleanPrice, cleanStock, cleanReorder);
            } else {
                db.update("UPDATE products SET name = ?, category = ?, price = ?, stock = ?, reorder_level = ? WHERE id = ?",
                        cleanName, cleanCategory, cleanPrice, cleanStock, cleanReorder, id);
            }
        } catch (DataException error) {
            if (error.isDuplicate()) {
                throw new ValidationException("A product with that name already exists.");
            }
            throw error;
        }
    }

    /** Hides the product but keeps it for past orders. */
    public void remove(User actor, int id) {
        Access.require(actor, Role.ADMIN);
        db.update("UPDATE products SET active = FALSE WHERE id = ?", id);
    }

    public int lowStockCount() {
        return db.count("SELECT COUNT(*) FROM products WHERE active AND stock <= reorder_level");
    }
}
