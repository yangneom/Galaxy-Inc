package com.galaxyinc;

import com.galaxyinc.db.Database;
import com.galaxyinc.service.AuthService;
import com.galaxyinc.service.BookingService;
import com.galaxyinc.service.EmployeeService;
import com.galaxyinc.service.OrderService;
import com.galaxyinc.service.ProductService;

/** The application's services, built once from one database. */
public class Services {
    public final AuthService auth;
    public final ProductService products;
    public final OrderService orders;
    public final BookingService bookings;
    public final EmployeeService employees;

    public Services(Database db) {
        auth = new AuthService(db);
        products = new ProductService(db);
        orders = new OrderService(db);
        bookings = new BookingService(db);
        employees = new EmployeeService(db);
    }
}
