package com.syncfit.ui;

import com.syncfit.data.AppState;
import com.syncfit.model.ProfileUpdate;
import com.syncfit.model.UserAccount;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import static com.syncfit.ui.UiSupport.button;
import static com.syncfit.ui.UiSupport.card;
import static com.syncfit.ui.UiSupport.head;
import static com.syncfit.ui.UiSupport.label;
import static com.syncfit.ui.UiSupport.page;
import static com.syncfit.ui.UiSupport.row;

public final class ProfileView {
    private final AppState state;
    private final Consumer<UserAccount> onUpdated;
    private final VBox body = new VBox(16);
    private final Map<String, TextField> fields = new LinkedHashMap<>();
    private final Label error = label("", "error");
    private boolean editing;
    private TextArea bioField;
    private Button editButton;
    private Button saveButton;
    private Label avatar;
    private Label headingName;
    private Label headingEmail;
    private Label headingTitle;

    public ProfileView(AppState state, Consumer<UserAccount> onUpdated) {
        this.state = state;
        this.onUpdated = onUpdated;
    }

    public Node create() {
        editButton = button("Edit profile", "outline", () -> setEditing(true));
        saveButton = button("Save changes", "primary", this::save);
        saveButton.setVisible(false);
        saveButton.setManaged(false);
        render();
        avatar = label(initials(state.user().fullName()), "avatar-lg");
        avatar.setMinSize(72, 72);
        avatar.setAlignment(Pos.CENTER);
        headingName = label(state.user().fullName(), "h2");
        headingEmail = label(state.user().email(), "muted");
        headingTitle = label(state.user().professionalTitle(), "muted");
        return page(head("My profile",
            "Keep your details current so employers can understand your experience.",
            row(8, editButton, saveButton)),
            card(row(16, avatar, new VBox(4, headingName, headingEmail, headingTitle)),
                body, error));
    }

    private void setEditing(boolean editing) {
        this.editing = editing;
        error.setText("");
        editButton.setVisible(!editing);
        editButton.setManaged(!editing);
        saveButton.setVisible(editing);
        saveButton.setManaged(editing);
        render();
    }

    private void render() {
        UserAccount user = state.user();
        fields.clear();
        body.getChildren().clear();
        addField("Full name", user.fullName());
        addField("Professional title", user.professionalTitle());
        addField("University", user.university());
        addField("Department", user.department());
        addField("Skills", user.skills());
        if (editing) {
            bioField = new TextArea(user.bio());
            bioField.setPromptText("A short introduction about your work and availability");
            bioField.setPrefRowCount(4);
            body.getChildren().add(new VBox(6, label("About you", "field"), bioField));
        } else {
            body.getChildren().add(new VBox(4,
                label("About you", "field"),
                label(user.bio().isBlank() ? "Add a short introduction to your profile." : user.bio(), "body-copy")));
        }
    }

    private void addField(String title, String value) {
        if (editing) {
            TextField field = new TextField(value);
            fields.put(title, field);
            body.getChildren().add(new VBox(6, label(title, "field"), field));
        } else {
            body.getChildren().add(new VBox(4, label(title, "field"),
                label(value.isBlank() ? "Not added yet" : value, "body-copy")));
        }
    }

    private void save() {
        try {
            ProfileUpdate update = new ProfileUpdate(
                fields.get("Full name").getText(),
                fields.get("Professional title").getText(),
                fields.get("University").getText(),
                fields.get("Department").getText(),
                fields.get("Skills").getText(),
                bioField.getText());
            saveButton.setDisable(true);
            UiSupport.runAsync(() -> state.updateProfile(update), updated -> {
                avatar.setText(initials(updated.fullName()));
                headingName.setText(updated.fullName());
                headingTitle.setText(updated.professionalTitle().isBlank()
                    ? "Complete your professional title" : updated.professionalTitle());
                saveButton.setDisable(false);
                setEditing(false);
                onUpdated.accept(updated);
            }, failure -> {
                error.setText(UiSupport.errorMessage(failure));
                saveButton.setDisable(false);
            });
        } catch (IllegalArgumentException exception) {
            error.setText(exception.getMessage());
        }
    }

    private static String initials(String fullName) {
        return java.util.Arrays.stream(fullName.trim().split("\\s+"))
            .filter(part -> !part.isBlank())
            .limit(2)
            .map(part -> part.substring(0, 1).toUpperCase(java.util.Locale.ROOT))
            .collect(java.util.stream.Collectors.joining());
    }
}
