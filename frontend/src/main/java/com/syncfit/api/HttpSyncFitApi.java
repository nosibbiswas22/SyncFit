package com.syncfit.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.syncfit.model.Applicant;
import com.syncfit.model.ApplicationStatus;
import com.syncfit.model.Candidate;
import com.syncfit.model.Job;
import com.syncfit.model.JobDraft;
import com.syncfit.model.ProfileUpdate;
import com.syncfit.model.UserAccount;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class HttpSyncFitApi implements SyncFitApi {
    private static final String DEFAULT_BASE_URL = "https://syncfitbd.vercel.app/api/v1/";

    private final HttpClient client;
    private final URI baseUri;
    private String token;
    private UserAccount currentUser;
    private final Set<String> savedJobIds = Collections.synchronizedSet(new HashSet<>());
    private final Set<String> appliedJobIds = Collections.synchronizedSet(new HashSet<>());

    public HttpSyncFitApi() {
        this(configuredBaseUrl());
    }

    public HttpSyncFitApi(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("The SyncFit API URL is required.");
        }
        String normalizedUrl = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
        try {
            baseUri = URI.create(normalizedUrl);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("The SyncFit API URL is invalid.", exception);
        }
        if (!"http".equalsIgnoreCase(baseUri.getScheme()) && !"https".equalsIgnoreCase(baseUri.getScheme())
            || baseUri.getHost() == null) {
            throw new IllegalArgumentException("The SyncFit API URL must be an absolute HTTP or HTTPS URL.");
        }
        client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .version(HttpClient.Version.HTTP_1_1)
            .build();
    }

    @Override
    public UserAccount signIn(String email, String password) {
        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);
        return authenticate("auth/login", body);
    }

    @Override
    public UserAccount signUp(String fullName, String email, String password) {
        JsonObject body = new JsonObject();
        body.addProperty("fullName", fullName);
        body.addProperty("email", email);
        body.addProperty("password", password);
        return authenticate("auth/signup", body);
    }

    @Override
    public void signOut(String userId) {
        requireCurrentUser(userId);
        send("POST", "auth/logout", null, true);
        clearSession();
    }

    @Override
    public UserAccount profile(String userId) {
        requireCurrentUser(userId);
        currentUser = mapUser(send("GET", "users/me", null, true).getAsJsonObject());
        return currentUser;
    }

    @Override
    public List<Job> jobs() {
        return mapJobs(send("GET", "jobs", null, false));
    }

    @Override
    public List<Job> savedJobs(String userId) {
        requireCurrentUser(userId);
        List<Job> jobs = mapJobs(send("GET", "users/me/saved-jobs", null, true));
        synchronized (savedJobIds) {
            savedJobIds.clear();
            jobs.forEach(job -> savedJobIds.add(job.id()));
        }
        return jobs;
    }

    @Override
    public List<Job> postedJobs(String userId) {
        requireCurrentUser(userId);
        return mapJobs(send("GET", "users/me/jobs", null, true));
    }

    @Override
    public List<Job> appliedJobs(String userId) {
        requireCurrentUser(userId);
        JsonArray applications = send("GET", "users/me/applications", null, true).getAsJsonArray();
        List<Job> jobs = new ArrayList<>();
        for (JsonElement element : applications) {
            JsonElement job = element.getAsJsonObject().get("job");
            if (job != null && job.isJsonObject()) {
                jobs.add(mapJob(job.getAsJsonObject()));
            }
        }
        return List.copyOf(jobs);
    }

    @Override
    public List<Applicant> myApplications(String userId) {
        requireCurrentUser(userId);
        JsonArray applications = send("GET", "users/me/applications", null, true).getAsJsonArray();
        List<Applicant> result = new ArrayList<>();
        for (JsonElement element : applications) {
            result.add(mapApplicant(element.getAsJsonObject()));
        }
        refreshAppliedJobIds(result);
        return List.copyOf(result);
    }

    @Override
    public boolean isSaved(String userId, String jobId) {
        requireCurrentUser(userId);
        return savedJobIds.contains(jobId);
    }

    @Override
    public boolean hasApplied(String userId, String jobId) {
        requireCurrentUser(userId);
        return appliedJobIds.contains(jobId);
    }

    @Override
    public void saveJob(String userId, String jobId) {
        requireCurrentUser(userId);
        send("PUT", "users/me/saved-jobs/" + pathSegment(jobId), null, true);
        savedJobIds.add(jobId);
    }

    @Override
    public void removeSavedJob(String userId, String jobId) {
        requireCurrentUser(userId);
        send("DELETE", "users/me/saved-jobs/" + pathSegment(jobId), null, true);
        savedJobIds.remove(jobId);
    }

    @Override
    public Applicant submitApplication(String userId, String jobId, String coverLetter, String resumeUrl) {
        requireCurrentUser(userId);
        JsonObject body = new JsonObject();
        body.addProperty("coverLetter", coverLetter);
        body.addProperty("resumeUrl", resumeUrl);
        Applicant application = mapApplicant(send("POST",
            "jobs/" + pathSegment(jobId) + "/applications", body, true).getAsJsonObject());
        appliedJobIds.add(jobId);
        return application;
    }

    @Override
    public Job createJob(String userId, JobDraft draft) {
        requireCurrentUser(userId);
        JsonObject body = new JsonObject();
        body.addProperty("title", draft.title());
        body.addProperty("company", currentUser.fullName());
        body.addProperty("mode", draft.mode());
        body.addProperty("type", draft.type());
        body.addProperty("hours", draft.hours() + " hours/day");
        body.addProperty("pay", draft.pay());
        body.addProperty("shift", draft.shift());
        body.addProperty("deadline", draft.deadline());
        body.add("skills", skillsArray(draft.skills()));
        return mapJob(send("POST", "jobs", body, true).getAsJsonObject());
    }

    @Override
    public List<Applicant> applicants(String userId, String jobId) {
        requireCurrentUser(userId);
        JsonArray applicants = send("GET", "jobs/" + pathSegment(jobId) + "/applications", null, true)
            .getAsJsonArray();
        List<Applicant> result = new ArrayList<>();
        for (JsonElement element : applicants) {
            result.add(mapApplicant(element.getAsJsonObject()));
        }
        return List.copyOf(result);
    }

    @Override
    public Applicant updateApplicationStatus(String userId, String applicationId, ApplicationStatus status) {
        requireCurrentUser(userId);
        if (status == null || status == ApplicationStatus.PENDING) {
            throw new IllegalArgumentException("Choose Accepted or Rejected.");
        }
        JsonObject body = new JsonObject();
        body.addProperty("status", status.name());
        return mapApplicant(send("PATCH", "applications/" + pathSegment(applicationId) + "/status", body, true)
            .getAsJsonObject());
    }

    @Override
    public UserAccount updateProfile(String userId, ProfileUpdate profile) {
        requireCurrentUser(userId);
        JsonObject body = new JsonObject();
        body.addProperty("fullName", profile.fullName());
        body.addProperty("professionalTitle", profile.professionalTitle());
        body.addProperty("university", profile.university());
        body.addProperty("department", profile.department());
        body.add("skills", skillsArray(profile.skills()));
        body.addProperty("bio", profile.bio());
        currentUser = mapUser(send("PATCH", "users/me", body, true).getAsJsonObject());
        return currentUser;
    }

    private UserAccount authenticate(String endpoint, JsonObject body) {
        clearSession();
        JsonObject response = send("POST", endpoint, body, false).getAsJsonObject();
        String receivedToken = string(response, "token");
        UserAccount receivedUser = mapUser(response.getAsJsonObject("user"));
        if (receivedToken.isBlank()) {
            throw new IllegalArgumentException("The SyncFit API did not return an authentication token.");
        }
        token = receivedToken;
        currentUser = receivedUser;
        try {
            savedJobs(receivedUser.id());
            myApplications(receivedUser.id());
            return receivedUser;
        } catch (RuntimeException exception) {
            clearSession();
            throw exception;
        }
    }

    private JsonElement send(String method, String path, JsonElement body, boolean authenticated) {
        HttpRequest.Builder request = HttpRequest.newBuilder(baseUri.resolve(path))
            .timeout(Duration.ofSeconds(30))
            .header("Accept", "application/json");
        if (authenticated) {
            if (token == null || token.isBlank()) {
                throw new IllegalArgumentException("Sign in to continue.");
            }
            request.header("Authorization", "Bearer " + token);
        }
        if (body != null) {
            request.header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(body.toString()));
        } else {
            request.method(method, HttpRequest.BodyPublishers.noBody());
        }

        HttpResponse<String> response;
        try {
            response = client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalArgumentException("The request to SyncFit was interrupted.", exception);
        } catch (IOException exception) {
            throw new IllegalArgumentException(
                "The request to the SyncFit API at " + baseUri + " failed: " + exception.getMessage(),
                exception);
        }

        String responseBody = response.body();
        JsonElement json = JsonParser.parseString(responseBody == null || responseBody.isBlank() ? "{}" : responseBody);
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            String message = json.isJsonObject() ? string(json.getAsJsonObject(), "message") : "";
            if (message.isBlank()) {
                message = "The SyncFit API request failed with status " + response.statusCode() + ".";
            }
            throw new IllegalArgumentException(message);
        }
        return json;
    }

    private UserAccount requireCurrentUser(String userId) {
        if (token == null || currentUser == null) {
            throw new IllegalArgumentException("Sign in to continue.");
        }
        if (!currentUser.id().equals(userId)) {
            throw new IllegalArgumentException("The active SyncFit session does not match this account.");
        }
        return currentUser;
    }

    private void clearSession() {
        token = null;
        currentUser = null;
        savedJobIds.clear();
        appliedJobIds.clear();
    }

    private void refreshAppliedJobIds(List<Applicant> applications) {
        synchronized (appliedJobIds) {
            appliedJobIds.clear();
            applications.forEach(application -> appliedJobIds.add(application.jobId()));
        }
    }

    private static List<Job> mapJobs(JsonElement json) {
        List<Job> result = new ArrayList<>();
        for (JsonElement element : json.getAsJsonArray()) {
            result.add(mapJob(element.getAsJsonObject()));
        }
        return List.copyOf(result);
    }

    private static Job mapJob(JsonObject json) {
        return new Job(
            string(json, "id"),
            string(json, "ownerId"),
            string(json, "title"),
            string(json, "company"),
            string(json, "mode"),
            string(json, "type"),
            parseHours(string(json, "hours")),
            string(json, "pay"),
            string(json, "shift"),
            string(json, "deadline"),
            skillsString(json.get("skills")));
    }

    private static Applicant mapApplicant(JsonObject json) {
        JsonObject candidateJson = json.has("candidate") && json.get("candidate").isJsonObject()
            ? json.getAsJsonObject("candidate") : new JsonObject();
        Candidate candidate = new Candidate(
            string(candidateJson, "id"),
            string(candidateJson, "name"),
            string(candidateJson, "headline"),
            string(candidateJson, "email"),
            skillsList(candidateJson.get("skills")));
        String appliedAt = string(json, "appliedAt");
        if (appliedAt.length() >= 10) {
            appliedAt = appliedAt.substring(0, 10);
        }
        return new Applicant(
            string(json, "id"),
            string(json, "jobId"),
            candidate,
            appliedAt,
            string(json, "coverLetter"),
            string(json, "resumeUrl"),
            ApplicationStatus.valueOf(string(json, "status").toUpperCase(Locale.ROOT)));
    }

    private static UserAccount mapUser(JsonObject json) {
        return new UserAccount(
            string(json, "id"),
            string(json, "fullName"),
            string(json, "email"),
            string(json, "professionalTitle"),
            string(json, "university"),
            string(json, "department"),
            skillsString(json.get("skills")),
            string(json, "bio"));
    }

    private static String skillsString(JsonElement skills) {
        if (skills == null || skills.isJsonNull()) {
            return "";
        }
        if (skills.isJsonArray()) {
            List<String> values = new ArrayList<>();
            for (JsonElement skill : skills.getAsJsonArray()) {
                if (!skill.isJsonNull()) {
                    values.add(skill.getAsString());
                }
            }
            return String.join(", ", values);
        }
        return skills.getAsString();
    }

    private static List<String> skillsList(JsonElement skills) {
        String joined = skillsString(skills);
        if (joined.isBlank()) {
            return List.of();
        }
        return java.util.Arrays.stream(joined.split(",")).map(String::trim).filter(value -> !value.isEmpty()).toList();
    }

    private static JsonArray skillsArray(String skills) {
        JsonArray result = new JsonArray();
        if (skills != null) {
            for (String skill : skills.split(",")) {
                String normalized = skill.trim();
                if (!normalized.isEmpty()) {
                    result.add(normalized);
                }
            }
        }
        return result;
    }

    private static int parseHours(String hours) {
        String digits = hours.replaceAll("[^0-9]", "");
        if (digits.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("The SyncFit API returned invalid job hours.", exception);
        }
    }

    private static String string(JsonObject json, String property) {
        JsonElement value = json.get(property);
        return value == null || value.isJsonNull() ? "" : value.getAsString();
    }

    private static String pathSegment(String value) {
        if (value == null || value.isBlank() || value.contains("/") || value.contains("\\") || value.contains("?")
            || value.contains("#")) {
            throw new IllegalArgumentException("The SyncFit API resource ID is invalid.");
        }
        return value;
    }

    private static String configuredBaseUrl() {
        String configured = System.getProperty("syncfit.api.baseUrl");
        if (configured == null || configured.isBlank()) {
            configured = System.getenv("SYNCFIT_API_URL");
        }
        return configured == null || configured.isBlank() ? DEFAULT_BASE_URL : configured.trim();
    }
}
