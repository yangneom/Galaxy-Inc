package com.galaxyinc.db;

import java.sql.SQLException;

public class DataException extends RuntimeException {
    public DataException(SQLException cause) {
        super("Database error: " + cause.getMessage(), cause);
    }

    /** True when a unique value, such as a username, already exists. */
    public boolean isDuplicate() {
        return ((SQLException) getCause()).getSQLState().startsWith("23");
    }
}
