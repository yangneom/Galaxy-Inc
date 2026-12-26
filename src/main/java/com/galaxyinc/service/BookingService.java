package com.galaxyinc.service;

import com.galaxyinc.db.DataException;
import com.galaxyinc.db.Database;
import com.galaxyinc.model.Booking;
import com.galaxyinc.model.Role;
import com.galaxyinc.model.ServiceItem;
import com.galaxyinc.model.User;
import java.time.LocalDate;
import java.util.List;

public class BookingService {
    public static final int FIRST_HOUR = 9;
    public static final int LAST_HOUR = 16;

    private final Database db;

    public BookingService(Database db) {
        this.db = db;
    }

    public List<ServiceItem> services() {
        return db.query("SELECT * FROM services ORDER BY name",
                row -> new ServiceItem(row.getInt("id"), row.getString("name"), row.getBigDecimal("price")));
    }

    public void request(User actor, ServiceItem service, LocalDate date, Integer hour) {
        Access.require(actor, Role.CUSTOMER);
        if (service == null || date == null || hour == null) {
            throw new ValidationException("Choose a service, date and time.");
        }
        if (!date.isAfter(LocalDate.now())) {
            throw new ValidationException("Choose a date after today.");
        }
        if (hour < FIRST_HOUR || hour > LAST_HOUR) {
            throw new ValidationException("Bookings start between 9:00 and 16:00.");
        }
        try {
            db.update("INSERT INTO bookings (customer_id, service_id, booking_date, booking_hour, slot_key) VALUES (?, ?, ?, ?, ?)",
                    actor.id(), service.id(), date, hour, service.id() + "|" + date + "|" + hour);
        } catch (DataException error) {
            if (error.isDuplicate()) {
                throw new ValidationException("That time is already booked. Please pick another.");
            }
            throw error;
        }
    }

    public List<Booking> list(User actor) {
        String sql = "SELECT b.*, u.full_name, s.name AS service_name FROM bookings b "
                + "JOIN users u ON u.id = b.customer_id JOIN services s ON s.id = b.service_id "
                + (actor.role() == Role.CUSTOMER ? "WHERE b.customer_id = ? " : "")
                + "ORDER BY b.booking_date, b.booking_hour";
        Object[] values = actor.role() == Role.CUSTOMER ? new Object[] {actor.id()} : new Object[0];
        return db.query(sql, row -> new Booking(row.getInt("id"), row.getString("full_name"), row.getString("service_name"),
                row.getDate("booking_date").toLocalDate(), row.getInt("booking_hour"), row.getString("status")), values);
    }

    public void confirm(User actor, int bookingId) {
        Access.require(actor, Role.ADMIN, Role.STAFF);
        if (db.update("UPDATE bookings SET status = 'CONFIRMED' WHERE id = ? AND status = 'REQUESTED'", bookingId) == 0) {
            throw new ValidationException("Only requested bookings can be confirmed.");
        }
    }

    public void cancel(User actor, int bookingId) {
        String own = actor.role() == Role.CUSTOMER ? " AND customer_id = " + actor.id() : "";
        if (db.update("UPDATE bookings SET status = 'CANCELLED', slot_key = NULL WHERE id = ? AND status <> 'CANCELLED'" + own,
                bookingId) == 0) {
            throw new ValidationException("That booking cannot be cancelled.");
        }
    }

    public int requestedCount() {
        return db.count("SELECT COUNT(*) FROM bookings WHERE status = 'REQUESTED'");
    }
}
