package com.syncfit.ui;

import com.syncfit.data.AppState;
import com.syncfit.model.Job;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.time.LocalDate;

import static com.syncfit.ui.UiSupport.button;
import static com.syncfit.ui.UiSupport.grow;
import static com.syncfit.ui.UiSupport.head;
import static com.syncfit.ui.UiSupport.label;
import static com.syncfit.ui.UiSupport.logo;
import static com.syncfit.ui.UiSupport.page;
import static com.syncfit.ui.UiSupport.row;
import static com.syncfit.ui.UiSupport.tags;
import static com.syncfit.ui.UiSupport.toast;

public final class JobsView {
    private final AppState state;
    private final Scene scene;
    private final Runnable onChange;
    private final Runnable onBrowse;
    private final boolean savedOnly;

    public JobsView(AppState state, Scene scene, Runnable onChange) {
        this(state, scene, onChange, false, () -> {});
    }

    public JobsView(AppState state, Scene scene, Runnable onChange, boolean savedOnly) {
        this(state, scene, onChange, savedOnly, () -> {});
    }

    public JobsView(AppState state, Scene scene, Runnable onChange, boolean savedOnly, Runnable onBrowse) {
        this.state = state;
        this.scene = scene;
        this.onChange = onChange;
        this.savedOnly = savedOnly;
        this.onBrowse = onBrowse;
    }

    public Node create() {
        TextField query = new TextField();
        query.setPromptText("Search by role, skill, or company");
        HBox.setHgrow(query, Priority.ALWAYS);
        ComboBox<String> type = new ComboBox<>(FXCollections.observableArrayList(
            "All job types", "Part-time", "Internship", "Full-time"));
        ComboBox<String> mode = new ComboBox<>(FXCollections.observableArrayList(
            "All work modes", "Remote", "Hybrid", "On-site"));
        ComboBox<String> sort = new ComboBox<>(FXCollections.observableArrayList(
            "Recommended", "Pay: high to low"));
        type.getSelectionModel().selectFirst();
        mode.getSelectionModel().selectFirst();
        sort.getSelectionModel().selectFirst();
        VBox list = new VBox(12);
        Label count = label("", "muted");
        List<Job> sourceJobs = new ArrayList<>();
        boolean[] loaded = {false};

        Runnable refresh = new Runnable() {
            @Override
            public void run() {
                if (!loaded[0]) {
                    return;
                }
                String search = query.getText().trim().toLowerCase(Locale.ROOT);
                List<Job> source = savedOnly ? sourceJobs
                    : sourceJobs.stream()
                        .filter(job -> !job.ownerId().equals(state.user().id()))
                        .filter(job -> !job.isExpired(LocalDate.now()))
                        .toList();
                List<Job> results = new ArrayList<>(source.stream().filter(job ->
                    (type.getValue().startsWith("All") || job.type().equals(type.getValue())) &&
                    (mode.getValue().startsWith("All") || job.mode().equals(mode.getValue())) &&
                    (search.isBlank() || (job.title() + " " + job.company() + " " + job.skills())
                        .toLowerCase(Locale.ROOT).contains(search)))
                    .toList());
                results.sort(sort.getValue().startsWith("Pay")
                    ? Comparator.comparingInt(JobsView::payMax).reversed()
                    : Comparator.comparingInt(JobsView.this::skillOverlap).reversed().thenComparing(Job::title));
                list.getChildren().clear();
                if (results.isEmpty()) {
                    if (savedOnly && source.isEmpty()) {
                        list.getChildren().add(emptySavedState());
                    } else if (!savedOnly && source.isEmpty()) {
                        list.getChildren().add(label("There are no open jobs right now. Please check back soon.", "empty-state"));
                    } else {
                        list.getChildren().add(label("No jobs match these filters. Try changing your search.", "empty-state"));
                    }
                } else {
                    results.stream().map(job -> jobCard(job, this, sourceJobs)).forEach(list.getChildren()::add);
                }
                count.setText(results.size() + (savedOnly ? " saved opportunities" : " matching opportunities"));
            }
        };
        query.textProperty().addListener((observable, previous, current) -> refresh.run());
        for (ComboBox<String> filter : List.of(type, mode, sort)) {
            filter.setOnAction(event -> refresh.run());
        }
        list.getChildren().add(label("Loading jobs…", "muted"));
        UiSupport.runAsync(() -> savedOnly ? state.savedJobs() : state.jobs(), jobs -> {
            sourceJobs.clear();
            sourceJobs.addAll(jobs);
            loaded[0] = true;
            refresh.run();
        }, failure -> {
            list.getChildren().setAll(label("Could not load jobs.", "error"));
            count.setText("");
            UiSupport.showError(scene, failure);
        });

        String title = savedOnly ? "Saved jobs" : "Find your fit";
        String subtitle = savedOnly
            ? "Your saved opportunities are ready whenever you are."
            : "Explore flexible opportunities that fit your schedule and skills.";
        return page(head(title, subtitle, null),
            row(10, query, type, mode, sort), count, list);
    }

    private Node emptySavedState() {
        VBox empty = new VBox(10,
            label("Your shortlist is ready for its first job.", "h2"),
            label("Save roles with the heart button and they will appear here.", "muted"),
            button("Browse jobs", "primary", onBrowse));
        empty.getStyleClass().add("empty-card");
        return empty;
    }

    private Node jobCard(Job job, Runnable refresh, List<Job> sourceJobs) {
        boolean expired = job.isExpired(LocalDate.now());
        Button save = new Button(state.isSaved(job) ? "♥" : "♡");
        save.getStyleClass().add("save-btn");
        save.setAccessibleText(state.isSaved(job) ? "Remove from saved jobs" : "Save job");
        save.setOnAction(event -> {
            save.setDisable(true);
            UiSupport.runAsync(() -> {
                state.toggleSaved(job);
                return null;
            }, ignored -> {
                boolean nowSaved = state.isSaved(job);
                save.setText(nowSaved ? "♥" : "♡");
                save.setAccessibleText(nowSaved ? "Remove from saved jobs" : "Save job");
                save.setDisable(false);
                if (savedOnly) {
                    sourceJobs.removeIf(sourceJob -> sourceJob.id().equals(job.id()));
                    refresh.run();
                }
            }, failure -> {
                save.setDisable(false);
                UiSupport.showError(scene, failure);
            });
        });
        HBox titleRow = row(10, label(job.title(), "h3"));
        if (expired) {
            titleRow.getChildren().add(label("Closed", "status-rejected"));
        }
        if (state.hasApplied(job)) {
            titleRow.getChildren().add(label("Applied", "status-accepted"));
        }
        VBox info = new VBox(8,
            titleRow,
            label(job.company() + "  ·  " + job.mode(), "muted"),
            label(job.shift() + "  ·  " + job.hours() + " hrs/day  ·  " + job.pay() + " / month", "muted"),
            label((expired ? "Deadline passed · " : "Apply by · ") + UiSupport.formatDate(job.deadline()),
                expired ? "status-rejected" : "muted"),
            tags(job.type() + "," + job.skills()));
        HBox result = row(14, logo(job.company()), info, grow(), save);
        result.getStyleClass().add("job-row");
        result.addEventFilter(MouseEvent.MOUSE_CLICKED, event -> {
            if (!isInside(save, event.getTarget())) {
                showJobDetail(job);
            }
        });
        return result;
    }

    private void showJobDetail(Job job) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(job.title());
        dialog.setResizable(true);
        dialog.initOwner(scene.getWindow());
        ButtonType apply = new ButtonType("Submit application", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, apply);
        dialog.getDialogPane().getStylesheets().addAll(scene.getStylesheets());

        TextArea message = new TextArea();
        message.setPromptText("Share why this role interests you");
        message.setPrefRowCount(5);
        message.setWrapText(true);
        TextField resume = new TextField();
        resume.setPromptText("https://... (optional)");
        Label error = label("", "error");
        VBox details = new VBox(14,
            row(12, logo(job.company()), new VBox(label(job.title(), "h2"),
                label(job.company() + "  ·  " + job.mode(), "muted"))),
            row(8, label(job.type(), "tag"), label(job.hours() + " hrs/day", "tag"),
                label(job.pay() + " / month", "tag")),
            label("Shift  ·  " + job.shift(), "strong"),
            label((job.isExpired(LocalDate.now()) ? "Application closed · " : "Apply by · ")
                + UiSupport.formatDate(job.deadline()),
                job.isExpired(LocalDate.now()) ? "status-rejected" : "muted"),
            label("Skills  ·  " + job.skills(), "muted"),
            label("Application note", "field"),
            message,
            label("Resume or portfolio link", "field"),
            resume,
            label("Your application is sent to the employer for review.", "muted"),
            error);
        details.setPadding(new Insets(8));
        ScrollPane scroll = new ScrollPane(details);
        scroll.setFitToWidth(true);
        scroll.setPrefViewportHeight(440);
        dialog.getDialogPane().setContent(scroll);
        Button applyButton = (Button) dialog.getDialogPane().lookupButton(apply);
        applyButton.getStyleClass().add("primary");
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL)).getStyleClass().add("outline");
        if (job.isExpired(LocalDate.now())) {
            applyButton.setText("Deadline passed");
            applyButton.setDisable(true);
        } else if (state.hasApplied(job)) {
            applyButton.setText("Already applied");
            applyButton.setDisable(true);
        }
        applyButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            if (message.getText().trim().length() < 20) {
                error.setText("Add a short note of at least 20 characters.");
                event.consume();
            } else if (state.hasApplied(job)) {
                error.setText("You have already applied for this role.");
                event.consume();
            } else {
                event.consume();
                applyButton.setDisable(true);
                String coverLetter = message.getText();
                String resumeUrl = resume.getText();
                UiSupport.runAsync(() -> state.apply(job, coverLetter, resumeUrl), application -> {
                    applyButton.setDisable(false);
                    dialog.setResult(apply);
                    dialog.close();
                }, failure -> {
                    error.setText(UiSupport.errorMessage(failure));
                    applyButton.setDisable(false);
                });
            }
        });
        dialog.showAndWait().filter(button -> button == apply).ifPresent(button -> {
            toast(scene, "Application submitted. You can track it from your overview.");
            onChange.run();
        });
    }

    private static boolean isInside(Node parent, Object target) {
        Node node = target instanceof Node targetNode ? targetNode : null;
        while (node != null) {
            if (node == parent) {
                return true;
            }
            node = node.getParent();
        }
        return false;
    }

    private static int payMax(Job job) {
        String digits = job.pay().replaceAll("[^0-9–k-]", "");
        try {
            return Integer.parseInt(digits.substring(digits.indexOf('–') + 1).replace("k", "").trim()) * 1000;
        } catch (NumberFormatException | StringIndexOutOfBoundsException ignored) {
            return 0;
        }
    }

    private int skillOverlap(Job job) {
        Set<String> profileSkills = new HashSet<>();
        for (String skill : state.user().skills().split(",")) {
            profileSkills.add(skill.trim().toLowerCase(Locale.ROOT));
        }
        int overlap = 0;
        for (String skill : job.skills().split(",")) {
            if (profileSkills.contains(skill.trim().toLowerCase(Locale.ROOT))) {
                overlap++;
            }
        }
        return overlap;
    }
}
