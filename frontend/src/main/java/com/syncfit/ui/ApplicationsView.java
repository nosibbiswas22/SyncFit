package com.syncfit.ui;

import com.syncfit.data.AppState;
import com.syncfit.model.Applicant;
import com.syncfit.model.Job;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.Map;

import static com.syncfit.ui.UiSupport.card;
import static com.syncfit.ui.UiSupport.grow;
import static com.syncfit.ui.UiSupport.head;
import static com.syncfit.ui.UiSupport.label;
import static com.syncfit.ui.UiSupport.logo;
import static com.syncfit.ui.UiSupport.page;
import static com.syncfit.ui.UiSupport.row;

public final class ApplicationsView {
    private final AppState state;
    private final Runnable onFindJobs;

    public ApplicationsView(AppState state, Runnable onFindJobs) {
        this.state = state;
        this.onFindJobs = onFindJobs;
    }

    public Node create() {
        VBox applications = new VBox(12);
        Label summary = label("Loading your applications…", "muted");
        VBox root = page(head("My applications",
            "Track employer decisions, application dates, and deadlines.", null),
            summary, applications);
        UiSupport.runAsync(() -> Map.entry(state.myApplications(), state.appliedJobs()), data -> {
            var records = data.getKey().stream()
                .sorted(Comparator.comparing(Applicant::appliedAt).reversed())
                .toList();
            var appliedJobs = data.getValue();
            root.getChildren().remove(summary);
            applications.getChildren().clear();
            if (records.isEmpty()) {
                VBox empty = new VBox(10,
                    label("No applications yet", "h2"),
                    label("When you apply for a role, its review status will appear here.", "muted"),
                    UiSupport.button("Browse jobs", "primary", onFindJobs));
                empty.getStyleClass().add("empty-card");
                applications.getChildren().add(empty);
            }
            for (Applicant application : records) {
                Job job = appliedJobs.stream()
                    .filter(item -> item.id().equals(application.jobId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                        "Application references missing job " + application.jobId()));
                applications.getChildren().add(applicationCard(application, job));
            }
        }, failure -> {
            summary.setText("Could not load your applications: " + UiSupport.errorMessage(failure));
            UiSupport.showError(null, failure);
        });
        return root;
    }

    private Node applicationCard(Applicant application, Job job) {
        boolean deadlinePassed = job.isExpired(LocalDate.now());
        String deadlineText = deadlinePassed
            ? "Deadline passed · " + UiSupport.formatDate(job.deadline())
            : "Deadline · " + UiSupport.formatDate(job.deadline());
        return card(
            row(14, logo(job.company()),
                new VBox(5,
                    label(job.title(), "h3"),
                    label(job.company() + " · " + job.mode(), "muted")),
                grow(), label(statusText(application), statusStyle(application))),
            new HBox(18,
                label("Applied · " + UiSupport.formatDate(application.appliedAt()), "muted"),
                label(deadlineText, deadlinePassed ? "status-rejected" : "muted")),
            label(job.type() + " · " + job.hours() + " hrs/day · " + job.pay() + " / month", "muted"));
    }

    private static String statusText(Applicant application) {
        String status = application.status().name().toLowerCase(java.util.Locale.ROOT);
        return Character.toUpperCase(status.charAt(0)) + status.substring(1);
    }

    private static String statusStyle(Applicant application) {
        return switch (application.status()) {
            case ACCEPTED -> "status-accepted";
            case REJECTED -> "status-rejected";
            case PENDING -> "status-pending";
        };
    }
}
