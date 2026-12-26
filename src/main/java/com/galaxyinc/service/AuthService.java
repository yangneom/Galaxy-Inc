package com.galaxyinc.service;

import com.galaxyinc.db.DataException;
import com.galaxyinc.db.Database;
import com.galaxyinc.model.Role;
import com.galaxyinc.model.User;
import com.galaxyinc.security.PasswordHasher;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class AuthService {
    private final Database db;

    public AuthService(Database db) {
        this.db = db;
    }

    public boolean needsFirstAdmin() {
        return db.count("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'") == 0;
    }

    public void createFirstAdmin(String username, String fullName, String password) {
        if (!needsFirstAdmin()) {
            throw new ValidationException("An administrator already exists.");
        }
        create(username, fullName, password, Role.ADMIN);
    }

    public void registerCustomer(String username, String fullName, String password) {
        create(username, fullName, password, Role.CUSTOMER);
    }

    public void createAccount(User actor, String username, String fullName, String password, Role role) {
        Access.require(actor, Role.ADMIN);
        create(username, fullName, password, role);
    }

    public User signIn(String username, String password) {
        record Credentials(User user, String hash) {
        }
        List<Credentials> found = db.query("SELECT * FROM users WHERE username = ? AND active",
                row -> new Credentials(map(row), row.getString("password_hash")), username.trim().toLowerCase());
        if (found.isEmpty() || !PasswordHasher.matches(password, found.get(0).hash())) {
            throw new ValidationException("Wrong username or password.");
        }
        return found.get(0).user();
    }

    public List<User> accounts(User actor) {
        Access.require(actor, Role.ADMIN);
        return db.query("SELECT * FROM users ORDER BY role, username", AuthService::map);
    }

    public void setActive(User actor, User target, boolean active) {
        Access.require(actor, Role.ADMIN);
        if (actor.id() == target.id()) {
            throw new ValidationException("You cannot deactivate your own account.");
        }
        db.update("UPDATE users SET active = ? WHERE id = ?", active, target.id());
    }

    private void create(String username, String fullName, String password, Role role) {
        String name = Validation.username(username);
        String display = Validation.text(fullName, "Full name", 100);
        String hash = PasswordHasher.hash(Validation.password(password));
        try {
            db.update("INSERT INTO users (username, full_name, password_hash, role) VALUES (?, ?, ?, ?)",
                    name, display, hash, role.name());
        } catch (DataException error) {
            if (error.isDuplicate()) {
                throw new ValidationException("That username is already taken.");
            }
            throw error;
        }
    }

    private static User map(ResultSet row) throws SQLException {
        return new User(row.getInt("id"), row.getString("username"), row.getString("full_name"),
                Role.valueOf(row.getString("role")), row.getBoolean("active"));
    }
}
