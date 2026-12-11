package com.syncfit.ui;

import com.syncfit.data.AppState;
import com.syncfit.model.Applicant;
import com.syncfit.model.ApplicationStatus;
import com.syncfit.model.Job;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static com.syncfit.ui.UiSupport.button;
import static com.syncfit.ui.UiSupport.card;
import static com.syncfit.ui.UiSupport.grow;
import static com.syncfit.ui.UiSupport.head;
import static com.syncfit.ui.UiSupport.label;
import static com.syncfit.ui.UiSupport.logo;
import static com.syncfit.ui.UiSupport.page;
import static com.syncfit.ui.UiSupport.row;

public final class OverviewView {
    private final AppState state;
    private final Runnable onFindJobs;
    private final Runnable onSavedJobs;
    private final Runnable onPostJobs;

    public OverviewView(AppState state, Runnable onFindJobs, Runnable onSavedJobs, Runnable onPostJobs) {
        this.state = state;
        this.onFindJobs = onFindJobs;
        this.onSavedJobs = onSavedJobs;
        this.onPostJobs = onPostJobs;
    }

    public Node create() {
        String firstName = state.user().fullName().split("\\s+")[0];
        VBox root = page(head(greeting() + ", " + firstName,
            "Find flexible work and manage your opportunities from one place.", null),
            label("Loading your workspace…", "muted"));
        UiSupport.runAsync(() -> new OverviewData(
            state.jobs(),
            state.myApplications(),
            state.appliedJobs(),
            state.savedJobs(),
            state.myPosts()), data -> render(root, firstName, data), failure -> {
                root.getChildren().setAll(
                    head(greeting() + ", " + firstName, "Find flexible work and manage your opportunities from one place.", null),
                    label("Could not load your workspace: " + UiSupport.errorMessage(failure), "error"));
                UiSupport.showError(null, failure);
            });
        return root;
    }

    private void render(VBox root, String firstName, OverviewData data) {
        HBox stats = new HBox(16,
            stat("Applications", String.valueOf(data.appliedJobs().size())),
            stat("Saved jobs", String.valueOf(data.savedJobs().size())),
            stat("Your job posts", String.valueOf(data.posts().size())));

        VBox applications = card(row(8, label("Recent applications", "h2"), grow(),
            button("Find jobs", "outline", onFindJobs)));
        if (data.applications().isEmpty()) {
            applications.getChildren().add(new VBox(6,
                label("Nothing submitted yet", "strong"),
                label("When you apply for a role, you can follow its status here.", "muted")));
        }
        for (Applicant application : data.applications()) {
            Optional<Job> job = data.jobs().stream()
                .filter(row -> row.id().equals(application.jobId())).findFirst();
            if (job.isPresent()) {
                applications.getChildren().add(row(12, logo(job.get().company()),
                    new VBox(label(job.get().title(), "strong"),
                        label(job.get().company() + " · Apply by " + UiSupport.formatDate(job.get().deadline()), "muted")),
                    grow(), label(statusText(application.status()), statusStyle(application.status()))));
            }
        }

        VBox recommendations = card(row(8, label("Recommended for you", "h2"), grow(),
            button("Saved jobs", "outline", onSavedJobs)));
        data.jobs().stream()
            .filter(job -> !job.ownerId().equals(state.user().id()))
            .filter(job -> !job.isExpired(LocalDate.now()))
            .filter(job -> data.applications().stream()
                .noneMatch(application -> application.jobId().equals(job.id())))
            .limit(3)
            .forEach(job -> recommendations.getChildren().add(row(12, logo(job.company()),
                new VBox(label(job.title(), "strong"),
                    label(job.company() + " · " + job.mode(), "muted"),
                    label("Apply by " + UiSupport.formatDate(job.deadline()), "row-hint")),
                grow(), label(job.pay() + " / month", "pill"))));

        root.getChildren().setAll(
            head(greeting() + ", " + firstName,
                "Find flexible work and manage your opportunities from one place.",
                button("Explore jobs", "primary", onFindJobs)),
            stats,
            row(10, button("Browse jobs", "primary", onFindJobs),
                button("View saved jobs", "outline", onSavedJobs),
                button("Post a job", "outline", onPostJobs)),
            applications,
            recommendations);
    }

    private record OverviewData(
            List<Job> jobs, List<Applicant> applications, List<Job> appliedJobs,
            List<Job> savedJobs, List<Job> posts) {}
    
    private Node stat(String title, String value) {
        VBox tile = card(label(title, "muted"), label(value, "stat"));
        HBox.setHgrow(tile, Priority.ALWAYS);
        tile.setMaxWidth(Double.MAX_VALUE);
        return tile;
    }

    private static String statusStyle(ApplicationStatus status) {
        return switch (status) {
            case ACCEPTED -> "status-accepted";
            case REJECTED -> "status-rejected";
            case PENDING -> "status-pending";
        };
    }

    private static String statusText(ApplicationStatus status) {
        String text = status.name().toLowerCase(java.util.Locale.ROOT);
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    private static String greeting() {
        int hour = LocalTime.now().getHour();
        if (hour < 12) {
            return "Good morning";
        }
        return hour < 18 ? "Good afternoon" : "Good evening";
    }
}
