package com.galaxyinc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.galaxyinc.db.Database;
import com.galaxyinc.model.CartLine;
import com.galaxyinc.model.Employee;
import com.galaxyinc.model.Product;
import com.galaxyinc.model.Role;
import com.galaxyinc.model.ServiceItem;
import com.galaxyinc.model.User;
import com.galaxyinc.service.ValidationException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/**
 * Runs against a throwaway database whose tables are DROPPED first.
 * Set GALAXY_TEST_URL, GALAXY_TEST_USER and GALAXY_TEST_PASSWORD to enable.
 */
@EnabledIfEnvironmentVariable(named = "GALAXY_TEST_URL", matches = ".+")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DatabaseTest {
    private static Services services;
    private static User admin;
    private static User staff;
    private static User customer;

    @BeforeAll
    static void resetDatabase() throws Exception {
        Database db = new Database(System.getenv("GALAXY_TEST_URL"), System.getenv("GALAXY_TEST_USER"),
                System.getenv("GALAXY_TEST_PASSWORD"));
        try (Connection connection = db.connect(); Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS payslips, employees, bookings, services, order_items, orders, products, users");
            for (String file : List.of("database/schema.sql", "database/seed.sql")) {
                String sql = Files.readString(Path.of(file)).replaceAll("(?m)^\\s*--.*$", "");
                for (String command : sql.split(";\\s*\\n")) {
                    if (!command.isBlank()) {
                        statement.execute(command);
                    }
                }
            }
        }
        services = new Services(db);
    }

    private static Product product(String name) {
        return services.products.search(name).get(0);
    }

    @Test
    @Order(1)
    void accountsAndSignIn() {
        assertTrue(services.auth.needsFirstAdmin());
        services.auth.createFirstAdmin("boss", "Test Admin", "sample123");
        admin = services.auth.signIn("boss", "sample123");
        services.auth.createAccount(admin, "clerk", "Test Staff", "sample123", Role.STAFF);
        services.auth.registerCustomer("buyer", "Test Buyer", "sample123");
        staff = services.auth.signIn("CLERK", "sample123");
        customer = services.auth.signIn("buyer", "sample123");

        assertThrows(ValidationException.class, () -> services.auth.createFirstAdmin("other", "Other", "sample123"));
        assertThrows(ValidationException.class, () -> services.auth.registerCustomer("buyer", "Again", "sample123"));
        assertThrows(ValidationException.class, () -> services.auth.signIn("buyer", "wrong-pass1"));
        assertThrows(ValidationException.class, () -> services.auth.signIn("' OR 1=1 --", "sample123"));
    }

    @Test
    @Order(2)
    void rolesAreEnforced() {
        assertThrows(ValidationException.class, () -> services.employees.employees(staff));
        assertThrows(ValidationException.class, () -> services.auth.accounts(customer));
        assertThrows(ValidationException.class,
                () -> services.products.save(customer, null, "X", "Y", "1", "1", "1"));
    }

    @Test
    @Order(3)
    void ordersMoveStockAndFailAsAWhole() {
        Product pen = product("Gel pen");
        Product lamp = product("Desk lamp");

        assertThrows(ValidationException.class, () -> services.orders.place(customer, null,
                List.of(new CartLine(pen, 2), new CartLine(lamp, 99))));
        assertEquals(25, product("Gel pen").stock());
        assertTrue(services.orders.list(customer).isEmpty());

        int id = services.orders.place(customer, null, List.of(new CartLine(pen, 2)));
        assertEquals(23, product("Gel pen").stock());
        assertEquals(0, new BigDecimal("240").compareTo(services.orders.list(customer).get(0).total()));

        services.orders.cancel(customer, id);
        assertEquals(25, product("Gel pen").stock());
        assertThrows(ValidationException.class, () -> services.orders.complete(staff, id));

        services.orders.place(staff, "Walk-in", List.of(new CartLine(lamp, 1)));
        assertEquals(0, new BigDecimal("750").compareTo(services.orders.completedSales()));
    }

    @Test
    @Order(4)
    void aSlotCanOnlyBeBookedOnce() {
        ServiceItem service = services.bookings.services().get(0);
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        services.bookings.request(customer, service, tomorrow, 10);
        assertThrows(ValidationException.class, () -> services.bookings.request(customer, service, tomorrow, 10));
        assertThrows(ValidationException.class, () -> services.bookings.request(customer, service, LocalDate.now(), 11));

        int id = services.bookings.list(staff).get(0).id();
        services.bookings.confirm(staff, id);
        services.bookings.cancel(customer, id);
        services.bookings.request(customer, service, tomorrow, 10);
    }

    @Test
    @Order(5)
    void onePayslipPerEmployeePerMonth() {
        Employee employee = services.employees.employees(admin).get(0);
        services.employees.createPayslip(admin, employee, "2026-11", "20", "0", "0");
        assertThrows(ValidationException.class,
                () -> services.employees.createPayslip(admin, employee, "2026-11", "20", "0", "0"));
        assertThrows(ValidationException.class,
                () -> services.employees.createPayslip(admin, employee, "November", "20", "0", "0"));
        assertEquals(1, services.employees.payslips(admin).size());
    }
}
