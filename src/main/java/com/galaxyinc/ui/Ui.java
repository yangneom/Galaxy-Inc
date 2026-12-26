package com.galaxyinc.ui;

import com.galaxyinc.service.ValidationException;
import java.math.BigDecimal;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Small building blocks shared by the screens. */
public final class Ui {
    private Ui() {
    }

    public static String peso(BigDecimal amount) {
        return String.format("\u20B1%,.2f", amount);
    }

    static Label heading(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("heading");
        return label;
    }

    static Button button(String text, Runnable action) {
        Button button = new Button(text);
        button.setOnAction(event -> attempt(action));
        return button;
    }

    static Button secondary(String text, Runnable action) {
        Button button = button(text, action);
        button.getStyleClass().add("secondary");
        return button;
    }

    static <T> TableView<T> table(String emptyText) {
        TableView<T> table = new TableView<>();
        table.setPlaceholder(new Label(emptyText));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);
        return table;
    }

    static <T> void column(TableView<T> table, String title, double width, Function<T, Object> value) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(value.apply(cell.getValue()))));
        table.getColumns().add(column);
    }

    /** A two-column form: pass label text and control in pairs. */
    static GridPane form(Object... pairs) {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        for (int i = 0; i < pairs.length; i += 2) {
            grid.addRow(i / 2, new Label((String) pairs[i]), (javafx.scene.Node) pairs[i + 1]);
        }
        return grid;
    }

    static HBox row(javafx.scene.Node... nodes) {
        HBox box = new HBox(10, nodes);
        box.getStyleClass().add("row");
        return box;
    }

    static VBox page(String title, javafx.scene.Node... nodes) {
        VBox box = new VBox(14, heading(title));
        box.getChildren().addAll(nodes);
        box.getStyleClass().add("page");
        return box;
    }

    static <T> T selected(TableView<T> table) {
        T item = table.getSelectionModel().getSelectedItem();
        if (item == null) {
            throw new ValidationException("Select a row first.");
        }
        return item;
    }

    static boolean confirm(String question) {
        return new Alert(Alert.AlertType.CONFIRMATION, question).showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    static void info(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    /** Runs a button action and turns problems into a message box. */
    static void attempt(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException error) {
            showError(error);
        }
    }

    public static void showError(Throwable error) {
        boolean expected = error instanceof ValidationException;
        if (!expected) {
            error.printStackTrace();
        }
        new Alert(expected ? Alert.AlertType.WARNING : Alert.AlertType.ERROR,
                expected ? error.getMessage() : "Something went wrong. Check the database connection.").showAndWait();
    }
}
