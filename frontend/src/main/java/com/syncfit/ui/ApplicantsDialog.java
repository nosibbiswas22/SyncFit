package com.syncfit.ui;

import com.syncfit.data.AppState;
import com.syncfit.model.Applicant;
import com.syncfit.model.ApplicationStatus;
import com.syncfit.model.Job;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Locale;
import java.util.stream.Collectors;

import static com.syncfit.ui.UiSupport.button;
import static com.syncfit.ui.UiSupport.card;
import static com.syncfit.ui.UiSupport.grow;
import static com.syncfit.ui.UiSupport.label;
import static com.syncfit.ui.UiSupport.page;
import static com.syncfit.ui.UiSupport.row;

final class ApplicantsDialog {
    private ApplicantsDialog() {}

    static void show(Job job, AppState state, Scene scene) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Applicants · " + job.title());
        dialog.setResizable(true);
        dialog.initOwner(scene.getWindow());
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().getStylesheets().addAll(scene.getStylesheets());
        ((Button) dialog.getDialogPane().lookupButton(ButtonType.CLOSE)).getStyleClass().add("outline");
        dialog.getDialogPane().setMinWidth(700);
        dialog.getDialogPane().setMinHeight(560);
        VBox applicants = new VBox(12);
        applicants.setPadding(new javafx.geometry.Insets(8, 2, 8, 2));
        Label summary = label("Loading applications…", "muted");
        Label error = label("", "error");
        ScrollPane scrollPane = new ScrollPane(applicants);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(440);
        VBox content = new VBox(14,
            UiSupport.head(job.title(), "", null),
            summary, error, scrollPane);
        content.setPadding(new javafx.geometry.Insets(12));
        dialog.getDialogPane().setContent(content);
        dialog.show();
        loadApplicants(applicants, summary, error, job, state, scene);
    }

    private static void loadApplicants(
            VBox container, Label summary, Label error, Job job, AppState state, Scene scene) {
        UiSupport.runAsync(() -> state.applicantsFor(job), rows -> {
            if (summary != null) {
                summary.setText(rows.size() + " application(s) · deadline " + UiSupport.formatDate(job.deadline())
                    + " · review each profile and choose an outcome");
            }
            error.setText("");
            renderApplicants(container, job, state, rows, error, scene);
        }, failure -> {
            if (summary != null) {
                summary.setText("Could not load applications.");
            }
            error.setText(UiSupport.errorMessage(failure));
            UiSupport.showError(scene, failure);
        });
    }

    private static void renderApplicants(
            VBox container, Job job, AppState state, java.util.List<Applicant> rows,
            Label error, Scene scene) {
        container.getChildren().clear();
        if (rows.isEmpty()) {
            VBox empty = new VBox(8,
                label("No applications yet", "h2"),
                label("Applications for this job will appear here when candidates apply.", "muted"));
            empty.getStyleClass().add("empty-card");
            container.getChildren().add(empty);
        }
        for (Applicant applicant : rows) {
            container.getChildren().add(applicantCard(applicant, state,
                () -> loadApplicants(container, null, error, job, state, scene), error));
        }
    }

    private static VBox applicantCard(Applicant applicant, AppState state, Runnable refresh, Label error) {
        ApplicationStatus status = applicant.status();
        String skills = applicant.candidate().skills().stream().collect(Collectors.joining(", "));
        Button accept = button("Accept applicant", "primary", () -> {});
        Button reject = button("Decline", "outline", () -> {});
        accept.setOnAction(event -> decide(
            applicant, state, ApplicationStatus.ACCEPTED, accept, reject, refresh, error));
        reject.setOnAction(event -> decide(
            applicant, state, ApplicationStatus.REJECTED, accept, reject, refresh, error));
        accept.setDisable(status == ApplicationStatus.ACCEPTED);
        reject.setDisable(status == ApplicationStatus.REJECTED);
        String statusStyle = switch (status) {
            case ACCEPTED -> "status-accepted";
            case REJECTED -> "status-rejected";
            case PENDING -> "status-pending";
        };
        Label statusLabel = label(status.name().toLowerCase(Locale.ROOT), statusStyle);
        HBox actions = row(8, grow(), accept, reject);
        return card(
            row(12, new VBox(4,
                label(applicant.candidate().name(), "h3"),
                label(applicant.candidate().headline(), "muted"),
                label(applicant.candidate().email() + "  ·  Applied " + applicant.appliedAt(), "muted")),
                grow(), statusLabel),
            new VBox(6, label("Application note", "field"), label(applicant.coverLetter(), "body-copy")),
            label("Skills  ·  " + (skills.isBlank() ? "Not provided" : skills), "muted"),
            resumeLink(applicant),
            actions);
    }

    private static void decide(
            Applicant applicant, AppState state, ApplicationStatus status,
            Button accept, Button reject, Runnable refresh, Label error) {
        accept.setDisable(true);
        reject.setDisable(true);
        error.setText("");
        UiSupport.runAsync(() -> state.decideApplicant(applicant, status), updated -> refresh.run(), failure -> {
            error.setText(UiSupport.errorMessage(failure));
            accept.setDisable(false);
            reject.setDisable(false);
        });
    }

    private static Node resumeLink(Applicant applicant) {
        if (applicant.resumeUrl().isBlank()) {
            return label("No resume link provided", "muted");
        }
        Button copyLink = new Button("Copy link");
        copyLink.getStyleClass().addAll("button", "outline");
        copyLink.setOnAction(event -> {
            ClipboardContent content = new ClipboardContent();
            content.putString(applicant.resumeUrl());
            copyLink.setText(Clipboard.getSystemClipboard().setContent(content) ? "Copied" : "Copy failed");
        });
        Label url = label(applicant.resumeUrl(), "resume-link");
        url.setMaxWidth(Double.MAX_VALUE);
        VBox linkDetails = new VBox(4, label("Resume or portfolio", "field"), url);
        HBox.setHgrow(linkDetails, Priority.ALWAYS);
        return row(10, linkDetails, copyLink);
    }
}
