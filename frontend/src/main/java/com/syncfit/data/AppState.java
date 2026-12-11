package com.syncfit.data;

import com.syncfit.api.DemoSyncFitApi;
import com.syncfit.api.SyncFitApi;
import com.syncfit.model.Applicant;
import com.syncfit.model.ApplicationStatus;
import com.syncfit.model.Job;
import com.syncfit.model.JobDraft;
import com.syncfit.model.ProfileUpdate;
import com.syncfit.model.UserAccount;

import java.util.List;
import java.util.Objects;

public final class AppState {
    private final SyncFitApi api;
    private UserAccount currentUser;

    public AppState() {
        this(new DemoSyncFitApi());
    }

    public AppState(SyncFitApi api) {
        this.api = Objects.requireNonNull(api, "API service is required.");
    }

    public UserAccount signIn(String email, String password) {
        currentUser = api.signIn(email, password);
        return currentUser;
    }

    public UserAccount signUp(String fullName, String email, String password) {
        currentUser = api.signUp(fullName, email, password);
        return currentUser;
    }

    public void signOut() {
        if (currentUser != null) {
            api.signOut(currentUser.id());
        }
        currentUser = null;
    }

    public UserAccount user() {
        if (currentUser == null) {
            throw new IllegalStateException("No user is signed in.");
        }
        return currentUser;
    }

    public List<Job> jobs() {
        return api.jobs();
    }

    public List<Job> myPosts() {
        return api.postedJobs(user().id());
    }

    public List<Job> savedJobs() {
        return api.savedJobs(user().id());
    }

    public List<Job> appliedJobs() {
        return api.appliedJobs(user().id());
    }

    public List<Applicant> myApplications() {
        return api.myApplications(user().id());
    }

    public int savedCount() {
        return savedJobs().size();
    }

    public int appliedCount() {
        return appliedJobs().size();
    }

    public boolean isSaved(Job job) {
        return api.isSaved(user().id(), job.id());
    }

    public void toggleSaved(Job job) {
        if (isSaved(job)) {
            api.removeSavedJob(user().id(), job.id());
        } else {
            api.saveJob(user().id(), job.id());
        }
    }

    public boolean hasApplied(Job job) {
        return api.hasApplied(user().id(), job.id());
    }

    public Applicant apply(Job job, String coverLetter, String resumeUrl) {
        return api.submitApplication(user().id(), job.id(), coverLetter, resumeUrl);
    }

    public Job createJob(JobDraft draft) {
        return api.createJob(user().id(), draft);
    }

    public List<Applicant> applicantsFor(Job job) {
        return api.applicants(user().id(), job.id());
    }

    public Applicant decideApplicant(Applicant applicant, ApplicationStatus status) {
        return api.updateApplicationStatus(user().id(), applicant.id(), status);
    }

    public UserAccount updateProfile(ProfileUpdate profile) {
        currentUser = api.updateProfile(user().id(), profile);
        return currentUser;
    }
}
