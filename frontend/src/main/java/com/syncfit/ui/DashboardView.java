package com.syncfit.ui;

import com.syncfit.data.AppState;
import com.syncfit.model.UserAccount;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.syncfit.ui.UiSupport.button;
import static com.syncfit.ui.UiSupport.image;
import static com.syncfit.ui.UiSupport.label;

public final class DashboardView {
    private final AppState state;
    private final Scene scene;
    private final Runnable onLogout;
    private final StackPane content = new StackPane();
    private final Map<String, Button> navigation = new LinkedHashMap<>();
    private String currentPage = "Overview";
    private Label accountName;
    private Label accountAvatar;
    private Button logoutButton;

    public DashboardView(AppState state, Scene scene, Runnable onLogout) {
        this.state = state;
        this.scene = scene;
        this.onLogout = onLogout;
    }

    public BorderPane create() {
        VBox sidebar = new VBox(6);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(250);
        ImageView fullLogo = new ImageView(image("/assets/syncfit-full-logo.png"));
        fullLogo.setFitWidth(210);
        fullLogo.setFitHeight(70);
        fullLogo.setPreserveRatio(true);
        fullLogo.setSmooth(true);
        VBox.setMargin(fullLogo, new Insets(0, 0, 14, 0));
        sidebar.getChildren().add(fullLogo);

        navigation.clear();
        for (String item : List.of("Overview", "Find jobs", "Saved jobs", "My applications", "Post jobs", "My profile")) {
            addNavigationItem(sidebar, item);
        }
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        accountAvatar = label(initials(state.user().fullName()), "avatar");
        accountAvatar.setMinSize(38, 38);
        accountAvatar.setAlignment(Pos.CENTER);
        accountName = label(state.user().fullName(), "strong");
        logoutButton = button("↪  Log out", "outline", this::signOut);
        sidebar.getChildren().addAll(spacer,
            UiSupport.row(10, accountAvatar, new VBox(accountName)),
            logoutButton);

        BorderPane root = new BorderPane(content);
        root.setLeft(sidebar);
        showPage("Overview");
        return root;
    }

    private void addNavigationItem(VBox sidebar, String item) {
        Button navButton = new Button(item, label(navigationIcon(item), "nav-icon"));
        navButton.getStyleClass().add("nav-link");
        navButton.setMaxWidth(Double.MAX_VALUE);
        navButton.setGraphicTextGap(12);
        navButton.setOnAction(event -> showPage(item));
        navigation.put(item, navButton);
        sidebar.getChildren().add(navButton);
    }

    private static String navigationIcon(String item) {
        return switch (item) {
            case "Overview" -> "⌂";
            case "Find jobs" -> "⌕";
            case "Saved jobs" -> "♡";
            case "My applications" -> "▤";
            case "Post jobs" -> "＋";
            case "My profile" -> "◉";
            default -> "";
        };
    }

    private static String initials(String fullName) {
        return java.util.Arrays.stream(fullName.trim().split("\\s+"))
            .filter(part -> !part.isBlank())
            .limit(2)
            .map(part -> part.substring(0, 1).toUpperCase(java.util.Locale.ROOT))
            .collect(java.util.stream.Collectors.joining());
    }

    private void showPage(String page) {
        currentPage = page;
        navigation.forEach((name, button) -> {
            button.getStyleClass().remove("active");
            if (name.equals(page)) {
                button.getStyleClass().add("active");
            }
        });

        Node view = switch (page) {
            case "Find jobs" -> new JobsView(state, scene, this::refreshCurrentPage).create();
            case "Saved jobs" -> new JobsView(state, scene, this::refreshCurrentPage,
                true, () -> showPage("Find jobs")).create();
            case "My applications" -> new ApplicationsView(state, () -> showPage("Find jobs")).create();
            case "Post jobs" -> new JobPostsView(state, scene, this::refreshCurrentPage).create();
            case "My profile" -> new ProfileView(state, this::updateAccount).create();
            default -> new OverviewView(state, () -> showPage("Find jobs"),
                () -> showPage("Saved jobs"), () -> showPage("Post jobs")).create();
        };
        ScrollPane scrollPane = new ScrollPane(view);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("page");
        content.getChildren().setAll(scrollPane);
    }

    private void refreshCurrentPage() {
        showPage(currentPage);
    }

    private void signOut() {
        logoutButton.setDisable(true);
        UiSupport.runAsync(() -> {
            state.signOut();
            return null;
        }, ignored -> onLogout.run(), failure -> {
            logoutButton.setDisable(false);
            UiSupport.showError(scene, failure);
        });
    }

    private void updateAccount(UserAccount user) {
        accountName.setText(user.fullName());
        accountAvatar.setText(initials(user.fullName()));
    }
}
