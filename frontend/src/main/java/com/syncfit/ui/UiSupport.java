package com.syncfit.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.concurrent.Task;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

final class UiSupport {
    private static final ExecutorService BACKGROUND = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "syncfit-background");
        thread.setDaemon(true);
        return thread;
    });

    private UiSupport() {}

    static <T> void runAsync(Callable<T> operation, Consumer<T> onSuccess, Consumer<Throwable> onFailure) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return operation.call();
            }
        };
        task.setOnSucceeded(event -> onSuccess.accept(task.getValue()));
        task.setOnFailed(event -> onFailure.accept(task.getException()));
        BACKGROUND.execute(task);
    }

    static void showError(Scene scene, Throwable error) {
        Alert alert = new Alert(Alert.AlertType.ERROR, errorMessage(error));
        alert.setHeaderText("SyncFit request failed");
        if (scene != null) {
            alert.getDialogPane().getStylesheets().addAll(scene.getStylesheets());
            if (scene.getWindow() != null) {
                alert.initOwner(scene.getWindow());
            }
        }
        alert.show();
    }

    static String errorMessage(Throwable error) {
        String message = error.getMessage();
        return message == null || message.isBlank() ? "The request could not be completed." : message;
    }

    static Image image(String path) {
        return new Image(Objects.requireNonNull(UiSupport.class.getResourceAsStream(path), "Missing resource " + path));
    }

    static Label label(String text, String... classes) {
        Label label = new Label(text);
        label.getStyleClass().addAll(classes);
        label.setWrapText(true);
        return label;
    }

    static Button button(String text, String style, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().addAll("button", style);
        button.setOnAction(event -> action.run());
        return button;
    }

    static VBox card(Node... children) {
        VBox box = new VBox(12, children);
        box.getStyleClass().add("card");
        return box;
    }

    static HBox row(double gap, Node... children) {
        HBox box = new HBox(gap, children);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    static Region grow() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }

    static HBox tags(String csv) {
        HBox tags = new HBox(6);
        for (String tag : csv.split(",")) {
            tags.getChildren().add(label(tag.trim(), "tag"));
        }
        return tags;
    }

    static Label logo(String text) {
        Label logo = new Label(text.substring(0, 1));
        logo.getStyleClass().add("logo");
        logo.setMinSize(44, 44);
        logo.setAlignment(Pos.CENTER);
        return logo;
    }

    static VBox head(String title, String subtitle, Node action) {
        VBox left = new VBox(4, label(title, "h1"), label(subtitle, "muted"));
        HBox header = row(10, left, grow());
        if (action != null) {
            header.getChildren().add(action);
        }
        return new VBox(header);
    }

    static HBox passwordField(PasswordField password) {
        TextField visiblePassword = new TextField(password.getText());
        visiblePassword.promptTextProperty().bind(password.promptTextProperty());
        visiblePassword.textProperty().bindBidirectional(password.textProperty());
        visiblePassword.setVisible(false);
        visiblePassword.setManaged(false);

        StackPane input = new StackPane(password, visiblePassword);
        input.setMaxWidth(Double.MAX_VALUE);
        password.setMaxWidth(Double.MAX_VALUE);
        visiblePassword.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(input, Priority.ALWAYS);

        Ellipse eye = new Ellipse(8, 5);
        eye.setFill(Color.TRANSPARENT);
        eye.getStyleClass().add("password-eye-outline");
        Circle pupil = new Circle(2);
        pupil.getStyleClass().add("password-eye-pupil");
        Line slash = new Line(-7, 7, 7, -7);
        slash.getStyleClass().add("password-eye-slash");
        slash.setVisible(false);
        StackPane eyeIcon = new StackPane(eye, pupil, slash);
        eyeIcon.setPrefSize(22, 18);

        ToggleButton toggle = new ToggleButton();
        toggle.getStyleClass().add("password-toggle");
        toggle.setGraphic(eyeIcon);
        toggle.setAccessibleText("Show password");
        toggle.setMinWidth(38);
        toggle.setOnAction(event -> {
            boolean showPassword = toggle.isSelected();
            password.setVisible(!showPassword);
            password.setManaged(!showPassword);
            visiblePassword.setVisible(showPassword);
            visiblePassword.setManaged(showPassword);
            slash.setVisible(showPassword);
            toggle.setAccessibleText(showPassword ? "Hide password" : "Show password");
        });

        return new HBox(6, input, toggle);
    }

    static VBox page(Node... children) {
        VBox page = new VBox(20, children);
        page.setPadding(new Insets(28, 36, 36, 36));
        return page;
    }

    static String formatDate(String date) {
        return LocalDate.parse(date).format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH));
    }

    static void toast(Scene scene, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setHeaderText(null);
        if (scene != null) {
            alert.getDialogPane().getStylesheets().addAll(scene.getStylesheets());
            if (scene.getWindow() != null) {
                alert.initOwner(scene.getWindow());
            }
        }
        alert.showAndWait();
    }
}
