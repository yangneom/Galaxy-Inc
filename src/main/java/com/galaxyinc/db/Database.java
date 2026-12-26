package com.galaxyinc.db;

import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** Opens connections and removes the repetitive parts of JDBC. */
public class Database {
    public interface Mapper<T> {
        T map(ResultSet row) throws SQLException;
    }

    public interface Work<T> {
        T run(Connection connection) throws SQLException;
    }

    private final String url;
    private final String user;
    private final String password;

    public Database(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /** Reads db.properties from the folder the app is started in. */
    public static Database fromFile(Path path) throws IOException {
        Properties settings = new Properties();
        try (Reader reader = Files.newBufferedReader(path)) {
            settings.load(reader);
        }
        return new Database(settings.getProperty("url"), settings.getProperty("user"), settings.getProperty("password", ""));
    }

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public <T> List<T> query(String sql, Mapper<T> mapper, Object... values) {
        try (Connection connection = connect()) {
            return query(connection, sql, mapper, values);
        } catch (SQLException error) {
            throw new DataException(error);
        }
    }

    public static <T> List<T> query(Connection connection, String sql, Mapper<T> mapper, Object... values) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, values);
            try (ResultSet rows = statement.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rows.next()) {
                    result.add(mapper.map(rows));
                }
                return result;
            }
        }
    }

    public int count(String sql, Object... values) {
        return query(sql, row -> row.getInt(1), values).get(0);
    }

    public BigDecimal sum(String sql, Object... values) {
        return query(sql, row -> row.getBigDecimal(1), values).get(0);
    }

    public int update(String sql, Object... values) {
        try (Connection connection = connect()) {
            return update(connection, sql, values);
        } catch (SQLException error) {
            throw new DataException(error);
        }
    }

    public static int update(Connection connection, String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, values);
            return statement.executeUpdate();
        }
    }

    public static int insert(Connection connection, String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, values);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    /** Runs several statements as one unit: all are saved, or none. */
    public <T> T transaction(Work<T> work) {
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try {
                T result = work.run(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException error) {
                connection.rollback();
                throw error;
            }
        } catch (SQLException error) {
            throw new DataException(error);
        }
    }

    private static void bind(PreparedStatement statement, Object[] values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            statement.setObject(i + 1, values[i]);
        }
    }
}
