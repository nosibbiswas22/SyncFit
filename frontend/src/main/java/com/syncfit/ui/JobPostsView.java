package com.syncfit.ui;

import com.syncfit.data.AppState;
import com.syncfit.model.JobDraft;
import com.syncfit.model.Job;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.Cursor;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static com.syncfit.ui.UiSupport.button;
import static com.syncfit.ui.UiSupport.grow;
import static com.syncfit.ui.UiSupport.head;
import static com.syncfit.ui.UiSupport.label;
import static com.syncfit.ui.UiSupport.logo;
import static com.syncfit.ui.UiSupport.page;
import static com.syncfit.ui.UiSupport.row;
import static com.syncfit.ui.UiSupport.toast;

public final class JobPostsView {
    private final AppState state;
    private final Scene scene;
    private final Runnable onChanged;

    public JobPostsView(AppState state, Scene scene, Runnable onChanged) {
        this.state = state;
        this.scene = scene;
        this.onChanged = onChanged;
    }

    public Node create() {
        VBox posts = new VBox(12);
        Label summary = label("Loading your job posts…", "muted");
        Node root = page(head("Manage your jobs", summary.getText(),
            button("＋ Create a job", "primary", this::createJob)), posts);
        posts.getChildren().add(label("Loading jobs…", "muted"));
        UiSupport.runAsync(() -> {
            var jobs = state.myPosts();
            Map<String, Integer> applicantCounts = new HashMap<>();
            for (Job job : jobs) {
                applicantCounts.put(job.id(), state.applicantsFor(job).size());
            }
            return Map.entry(jobs, applicantCounts);
        }, data -> {
            var jobs = data.getKey();
            Map<String, Integer> applicantCounts = data.getValue();
            summary.setText(jobs.size() + " listing(s) · select a job to review applicants.");
            posts.getChildren().clear();
            if (jobs.isEmpty()) {
                VBox empty = new VBox(10,
                    label("Your employer workspace is ready.", "h2"),
                    label("Publish your first role to start receiving applications.", "muted"),
                    button("Create your first job", "primary", this::createJob));
                empty.getStyleClass().add("empty-card");
                posts.getChildren().add(empty);
            }
            for (Job job : jobs) {
                boolean expired = job.isExpired(LocalDate.now());
                HBox post = row(14,
                    logo(job.company()),
                    new VBox(label(job.title(), "h3"),
                        label(job.type() + " · " + job.mode() + " · " + job.hours() + " hrs/day", "muted"),
                        label((expired ? "Closed · " : "Apply by · ") + UiSupport.formatDate(job.deadline()), "row-hint"),
                        label("Select to review applications", "row-hint")),
                    grow(),
                    new VBox(label(String.valueOf(applicantCounts.get(job.id())), "strong"),
                        label("applications", "muted")),
                    label(expired ? "Closed" : "Active", expired ? "status-rejected" : "status-accepted"));
                post.getStyleClass().add("job-row");
                post.setCursor(Cursor.HAND);
                post.setOnMouseClicked(event -> ApplicantsDialog.show(job, state, scene));
                posts.getChildren().add(post);
            }
        }, failure -> {
            summary.setText("Could not load your job posts.");
            posts.getChildren().setAll(label(UiSupport.errorMessage(failure), "error"));
            UiSupport.showError(scene, failure);
        });
        return root;
    }

    private void createJob() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Create a job listing");
        dialog.setResizable(true);
        dialog.initOwner(scene.getWindow());
        ButtonType publish = new ButtonType("Publish job", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, publish);
        dialog.getDialogPane().getStylesheets().addAll(scene.getStylesheets());
        ((javafx.scene.control.Button) dialog.getDialogPane().lookupButton(publish)).getStyleClass().add("primary");
        ((javafx.scene.control.Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL)).getStyleClass().add("outline");
        TextField title = new TextField();
        TextField hours = new TextField();
        TextField pay = new TextField();
        TextField skills = new TextField();
        TextField start = new TextField("4:00 PM");
        TextField end = new TextField("6:00 PM");
        DatePicker deadline = new DatePicker(LocalDate.now().plusDays(30));
        deadline.setEditable(false);
        LocalDate today = LocalDate.now();
        deadline.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(today));
            }
        });
        title.setPromptText("e.g. Frontend Developer Intern");
        hours.setPromptText("15");
        pay.setPromptText("e.g. 12000");
        skills.setPromptText("JavaScript, React, CSS");
        ComboBox<String> type = new ComboBox<>(FXCollections.observableArrayList("Part-time", "Internship", "Full-time"));
        ComboBox<String> mode = new ComboBox<>(FXCollections.observableArrayList("Remote", "Hybrid", "On-site"));
        type.getSelectionModel().selectFirst();
        mode.getSelectionModel().selectFirst();
        Label error = label("", "error");
        javafx.scene.control.Button publishButton =
            (javafx.scene.control.Button) dialog.getDialogPane().lookupButton(publish);
        publishButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            try {
                if (title.getText().isBlank()) {
                    throw new IllegalArgumentException("Job title is required.");
                }
                int dailyHours = Integer.parseInt(hours.getText().trim());
                if (dailyHours < 1 || dailyHours > 24) {
                    throw new IllegalArgumentException("Hours must be 1–24 per day.");
                }
                DateTimeFormatter format = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
                LocalTime startTime = LocalTime.parse(start.getText().trim(), format);
                LocalTime endTime = LocalTime.parse(end.getText().trim(), format);
                if (!endTime.isAfter(startTime)) {
                    throw new IllegalArgumentException("End time must be after start time.");
                }
                String payAmount = pay.getText().trim();
                if (!payAmount.matches("(?:\\d+|\\d{1,3}(?:,\\d{3})+)(?:\\.\\d{1,2})?")) {
                    throw new IllegalArgumentException("Enter one monthly pay amount, not a range.");
                }
                BigDecimal monthlyPay = new BigDecimal(payAmount.replace(",", ""));
                if (monthlyPay.signum() <= 0) {
                    throw new IllegalArgumentException("Monthly pay must be greater than zero.");
                }
                JobDraft draft = new JobDraft(title.getText().trim(), mode.getValue(), type.getValue(), dailyHours,
                    "৳ " + monthlyPay.stripTrailingZeros().toPlainString(),
                    startTime.format(format) + " – " + endTime.format(format),
                    deadline.getValue() == null ? "" : deadline.getValue().toString(),
                    skills.getText().isBlank() ? "General" : skills.getText());
                event.consume();
                publishButton.setDisable(true);
                UiSupport.runAsync(() -> state.createJob(draft), job -> {
                    dialog.setResult(publish);
                    dialog.close();
                }, failure -> {
                    error.setText(UiSupport.errorMessage(failure));
                    publishButton.setDisable(false);
                });
            } catch (NumberFormatException exception) {
                error.setText("Enter hours as a number.");
                event.consume();
            } catch (java.time.format.DateTimeParseException exception) {
                error.setText("Use 12-hour time like 4:00 PM.");
                event.consume();
            } catch (IllegalArgumentException exception) {
                error.setText(exception.getMessage());
                event.consume();
            }
        });
        GridPane fields = new GridPane();
        fields.setHgap(12);
        fields.setVgap(10);
        Object[][] inputs = {
            {"Job title", title}, {"Work type", type}, {"Work mode", mode}, {"Hours per day", hours},
            {"Start time (AM/PM)", start}, {"End time (AM/PM)", end}, {"Monthly pay (৳)", pay},
            {"Application deadline", deadline}, {"Skills", skills}
        };
        for (int i = 0; i < inputs.length; i++) {
            fields.add(label((String) inputs[i][0], "field"), i % 2 * 2, i / 2);
            fields.add((Node) inputs[i][1], i % 2 * 2 + 1, i / 2);
        }
        dialog.getDialogPane().setContent(new VBox(10, fields, error));
        dialog.showAndWait().filter(button -> button == publish).ifPresent(button -> {
            toast(scene, "Job posted successfully.");
            onChanged.run();
        });
    }
}
