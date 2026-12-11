package com.syncfit.api;

import com.syncfit.model.Applicant;
import com.syncfit.model.ApplicationStatus;
import com.syncfit.model.Job;
import com.syncfit.model.JobDraft;
import com.syncfit.model.ProfileUpdate;
import com.syncfit.model.UserAccount;

import java.util.List;

public interface SyncFitApi {
    UserAccount signIn(String email, String password);
    UserAccount signUp(String fullName, String email, String password);
    void signOut(String userId);
    UserAccount profile(String userId);
    List<Job> jobs();
    List<Job> savedJobs(String userId);
    List<Job> postedJobs(String userId);
    List<Job> appliedJobs(String userId);
    List<Applicant> myApplications(String userId);
    boolean isSaved(String userId, String jobId);
    boolean hasApplied(String userId, String jobId);
    void saveJob(String userId, String jobId);
    void removeSavedJob(String userId, String jobId);
    Applicant submitApplication(String userId, String jobId, String coverLetter, String resumeUrl);
    Job createJob(String userId, JobDraft draft);
    List<Applicant> applicants(String userId, String jobId);
    Applicant updateApplicationStatus(String userId, String applicationId, ApplicationStatus status);
    UserAccount updateProfile(String userId, ProfileUpdate profile);
}
