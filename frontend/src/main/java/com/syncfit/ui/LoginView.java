package com.syncfit.ui;

import com.syncfit.data.AppState;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import static com.syncfit.ui.UiSupport.button;
import static com.syncfit.ui.UiSupport.image;
import static com.syncfit.ui.UiSupport.label;
import static com.syncfit.ui.UiSupport.passwordField;

public final class LoginView {
    private LoginView() {}

    public static HBox create(AppState state, Runnable onAuthenticated) {
        VBox story = new VBox(18);
        story.getStyleClass().add("story");
        story.setPadding(new Insets(52, 64, 52, 64));
        story.setAlignment(Pos.CENTER_LEFT);
        javafx.scene.image.ImageView emblem = new javafx.scene.image.ImageView(image("/assets/syncfit-emblem.png"));
        emblem.setFitHeight(62);
        emblem.setPreserveRatio(true);
        StackPane emblemBadge = new StackPane(emblem);
        emblemBadge.setMinSize(92, 92);
        emblemBadge.setPrefSize(92, 92);
        emblemBadge.setMaxSize(92, 92);
        Label title = label("Work that fits\nyour life.", "story-title");
        VBox featureList = new VBox(10,
            feature("⌕", "Discover flexible roles matched to your skills"),
            feature("♡", "Save opportunities and track applications"),
            feature("▣", "Post jobs and review applicants in one workspace"));
        story.getChildren().addAll(emblemBadge,
            title,
            label("Find your next opportunity or build a team. SyncFit gives you both in one workspace.", "story-sub"),
            featureList,
            label("© 2026 SyncFit · All Right Reserved", "story-foot"));

        boolean[] signingUp = {false};
        Label formTitle = label("Welcome back", "h1");
        Label formSubtitle = label("Sign in to pick up where you left off.", "muted");
        TextField fullName = new TextField();
        fullName.setPromptText("Your full name");
        VBox fullNameField = field("Full name", fullName);
        fullNameField.setVisible(false);
        fullNameField.setManaged(false);
        TextField email = new TextField();
        email.setPromptText("you@example.com");
        PasswordField password = new PasswordField();
        password.setPromptText("At least 8 characters");
        PasswordField confirmPassword = new PasswordField();
        confirmPassword.setPromptText("Enter your password again");
        VBox confirmPasswordField = field("Confirm password", passwordField(confirmPassword));
        confirmPasswordField.setVisible(false);
        confirmPasswordField.setManaged(false);
        Label error = label("", "error");
        javafx.scene.control.Button submit = button("Sign in", "primary", () -> {});
        submit.setGraphic(label("↗", "auth-button-icon"));
        submit.setContentDisplay(ContentDisplay.RIGHT);
        submit.setGraphicTextGap(10);
        submit.setMaxWidth(Double.MAX_VALUE);
        Hyperlink switchMode = new Hyperlink("New to SyncFit? Create an account");
        switchMode.setGraphic(label("＋", "auth-switch-icon"));
        switchMode.setContentDisplay(ContentDisplay.RIGHT);
        switchMode.setGraphicTextGap(7);

        submit.setOnAction(event -> {
            error.setText("");
            boolean createAccount = signingUp[0];
            if (createAccount && !password.getText().equals(confirmPassword.getText())) {
                error.setText("The passwords do not match.");
                return;
            }
            String enteredName = fullName.getText();
            String enteredEmail = email.getText();
            String enteredPassword = password.getText();
            submit.setDisable(true);
            switchMode.setDisable(true);
            UiSupport.runAsync(() -> {
                if (createAccount) {
                    state.signUp(enteredName, enteredEmail, enteredPassword);
                } else {
                    state.signIn(enteredEmail, enteredPassword);
                }
                return null;
            }, ignored -> {
                submit.setDisable(false);
                switchMode.setDisable(false);
                onAuthenticated.run();
            }, failure -> {
                error.setText(UiSupport.errorMessage(failure));
                submit.setDisable(false);
                switchMode.setDisable(false);
            });
        });

        switchMode.setOnAction(event -> {
            signingUp[0] = !signingUp[0];
            error.setText("");
            formTitle.setText(signingUp[0] ? "Create your account" : "Welcome back");
            formSubtitle.setText(signingUp[0]
                ? "One account lets you find work and post jobs."
                : "Sign in to pick up where you left off.");
            submit.setText(signingUp[0] ? "Create account" : "Sign in");
            submit.setGraphic(label(signingUp[0] ? "＋" : "↗", "auth-button-icon"));
            switchMode.setText(signingUp[0]
                ? "Already have an account? Sign in"
                : "New to SyncFit? Create an account");
            switchMode.setGraphic(label(signingUp[0] ? "↗" : "＋", "auth-switch-icon"));
            fullNameField.setVisible(signingUp[0]);
            fullNameField.setManaged(signingUp[0]);
            confirmPasswordField.setVisible(signingUp[0]);
            confirmPasswordField.setManaged(signingUp[0]);
        });

        VBox form = new VBox(14,
            formTitle,
            formSubtitle,
            fullNameField,
            field("Email address", email),
            field("Password", passwordField(password)),
            confirmPasswordField,
            error,
            submit,
            switchMode);
        form.setMinWidth(0);
        form.setPrefWidth(460);
        form.setMaxWidth(480);
        form.getStyleClass().add("auth-card");
        StackPane right = new StackPane(form);
        right.getStyleClass().add("login-right");
        right.setAlignment(Pos.CENTER);
        right.setPadding(new Insets(32, 40, 32, 40));
        form.maxWidthProperty().bind(Bindings.createDoubleBinding(
            () -> Math.max(0, Math.min(480, right.getWidth() - 80)),
            right.widthProperty()));
        HBox.setHgrow(story, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);
        story.setMinWidth(0);
        right.setMinWidth(0);
        HBox layout = new HBox(story, right);
        story.prefWidthProperty().bind(layout.widthProperty().multiply(0.5));
        right.prefWidthProperty().bind(layout.widthProperty().multiply(0.5));
        return layout;
    }

    private static VBox field(String name, Node input) {
        if (input instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }
        VBox field = new VBox(6, label(name, "field"), input);
        field.setMaxWidth(Double.MAX_VALUE);
        return field;
    }

    private static HBox feature(String iconText, String text) {
        StackPane icon = new StackPane(label(iconText, "feature-icon"));
        icon.getStyleClass().add("feature-icon-wrap");
        icon.setMinSize(38, 38);
        icon.setPrefSize(38, 38);
        icon.setMaxSize(38, 38);
        Label description = label(text, "feature-text");
        HBox.setHgrow(description, Priority.ALWAYS);
        HBox item = new HBox(14, icon, description);
        item.setAlignment(Pos.CENTER_LEFT);
        item.getStyleClass().add("feature-item");
        return item;
    }
}
