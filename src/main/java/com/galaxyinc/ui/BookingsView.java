package com.galaxyinc.ui;

import com.galaxyinc.Services;
import com.galaxyinc.model.Booking;
import com.galaxyinc.model.Role;
import com.galaxyinc.model.ServiceItem;
import com.galaxyinc.model.User;
import com.galaxyinc.service.BookingService;
import java.time.LocalDate;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

class BookingsView extends VBox {
    BookingsView(Services services, User user) {
        boolean customer = user.role() == Role.CUSTOMER;
        TableView<Booking> table = Ui.table("No bookings yet.");
        Ui.column(table, "Date", 130, Booking::date);
        Ui.column(table, "Time", 80, b -> b.hour() + ":00");
        Ui.column(table, "Service", 260, Booking::serviceName);
        Ui.column(table, "Customer", 180, Booking::customerName);
        Ui.column(table, "Status", 120, Booking::status);
        Runnable refresh = () -> table.getItems().setAll(services.bookings.list(user));

        VBox page = Ui.page(customer ? "My bookings" : "Bookings", table);
        HBox actions = Ui.row(Ui.secondary("Cancel booking", () -> {
            Booking booking = Ui.selected(table);
            if (Ui.confirm("Cancel this booking?")) {
                services.bookings.cancel(user, booking.id());
                refresh.run();
            }
        }));

        if (customer) {
            ComboBox<ServiceItem> service = new ComboBox<>();
            service.getItems().setAll(services.bookings.services());
            service.setPromptText("Service");
            DatePicker date = new DatePicker(LocalDate.now().plusDays(1));
            ComboBox<Integer> hour = new ComboBox<>();
            for (int h = BookingService.FIRST_HOUR; h <= BookingService.LAST_HOUR; h++) {
                hour.getItems().add(h);
            }
            hour.setPromptText("Hour");
            page.getChildren().add(Ui.row(new Label("Book"), service, date, hour, Ui.button("Request booking", () -> {
                services.bookings.request(user, service.getValue(), date.getValue(), hour.getValue());
                refresh.run();
            })));
        } else {
            actions.getChildren().add(0, Ui.button("Confirm booking", () -> {
                services.bookings.confirm(user, Ui.selected(table).id());
                refresh.run();
            }));
        }
        page.getChildren().add(actions);
        getChildren().add(page);
        VBox.setVgrow(page, Priority.ALWAYS);
        refresh.run();
    }
}
