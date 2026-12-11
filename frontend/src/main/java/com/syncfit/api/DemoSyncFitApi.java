package com.syncfit.api;

import com.syncfit.data.DemoData;
import com.syncfit.model.Applicant;
import com.syncfit.model.ApplicationStatus;
import com.syncfit.model.Candidate;
import com.syncfit.model.Job;
import com.syncfit.model.JobDraft;
import com.syncfit.model.ProfileUpdate;
import com.syncfit.model.UserAccount;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.net.URI;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

public final class DemoSyncFitApi implements SyncFitApi {
    public static final String DEMO_EMAIL = "demo@syncfit.app";
    public static final String DEMO_PASSWORD = "Demo123!";

    private static final int PASSWORD_ITERATIONS = 120_000;
    private static final int PASSWORD_KEY_BITS = 256;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Set<String> WORK_MODES = Set.of("Remote", "Hybrid", "On-site");
    private static final Set<String> JOB_TYPES = Set.of("Part-time", "Internship", "Full-time");

    private final Map<String, UserAccount> usersById = new HashMap<>();
    private final Map<String, String> userIdsByEmail = new HashMap<>();
    private final Map<String, PasswordCredential> credentials = new HashMap<>();
    private final List<Job> jobs = new ArrayList<>(DemoData.loadJobs());
    private final List<Applicant> applicants = new ArrayList<>(DemoData.loadApplicants());
    private final Map<String, Set<String>> savedJobIds = new HashMap<>();
    private final Map<String, ApplicationStatus> applicationStatuses = new HashMap<>();

    public DemoSyncFitApi() {
        registerDemoUser();
    }

    @Override
    public UserAccount signIn(String email, String password) {
        String normalizedEmail = normalizeEmail(email);
        String userId = userIdsByEmail.get(normalizedEmail);
        PasswordCredential credential = userId == null ? null : credentials.get(userId);
        if (credential == null || password == null || !credential.matches(password)) {
            throw new IllegalArgumentException("Email or password is incorrect.");
        }
        return usersById.get(userId);
    }

    @Override
    public void signOut(String userId) {
        requireUser(userId);
    }

    @Override
    public UserAccount profile(String userId) {
        return requireUser(userId);
    }

    @Override
    public UserAccount signUp(String fullName, String email, String password) {
        String name = required(fullName, "Enter your full name.");
        String normalizedEmail = normalizeEmail(email);
        if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Use a password with at least 8 characters.");
        }
        if (userIdsByEmail.containsKey(normalizedEmail)) {
            throw new IllegalArgumentException("An account already exists for this email.");
        }

        UserAccount user = new UserAccount(UUID.randomUUID().toString(), name, normalizedEmail,
            "Job seeker", "", "", "", "");
        PasswordCredential credential = PasswordCredential.create(password);
        usersById.put(user.id(), user);
        userIdsByEmail.put(normalizedEmail, user.id());
        credentials.put(user.id(), credential);
        return user;
    }

    @Override
    public List<Job> jobs() {
        return List.copyOf(jobs);
    }

    @Override
    public List<Job> savedJobs(String userId) {
        Set<String> saved = savedJobIds.getOrDefault(requireUser(userId).id(), Set.of());
        return jobs.stream().filter(job -> saved.contains(job.id())).toList();
    }

    @Override
    public List<Job> postedJobs(String userId) {
        String id = requireUser(userId).id();
        return jobs.stream().filter(job -> job.ownerId().equals(id)).toList();
    }

    @Override
    public List<Job> appliedJobs(String userId) {
        String id = requireUser(userId).id();
        Set<String> appliedIds = applicants.stream()
            .filter(applicant -> applicant.candidate().id().equals(id))
            .map(Applicant::jobId)
            .collect(java.util.stream.Collectors.toSet());
        return jobs.stream().filter(job -> appliedIds.contains(job.id())).toList();
    }

    @Override
    public List<Applicant> myApplications(String userId) {
        String id = requireUser(userId).id();
        return applicants.stream().filter(applicant -> applicant.candidate().id().equals(id))
            .map(this::withCurrentStatus).toList();
    }

    @Override
    public boolean isSaved(String userId, String jobId) {
        return savedJobIds.getOrDefault(requireUser(userId).id(), Set.of()).contains(jobId);
    }

    @Override
    public boolean hasApplied(String userId, String jobId) {
        String id = requireUser(userId).id();
        return applicants.stream().anyMatch(applicant ->
            applicant.jobId().equals(jobId) && applicant.candidate().id().equals(id));
    }

    @Override
    public void saveJob(String userId, String jobId) {
        UserAccount user = requireUser(userId);
        Job job = requireJob(jobId);
        if (job.ownerId().equals(user.id())) {
            throw new IllegalArgumentException("You cannot save your own job post.");
        }
        if (job.isExpired(LocalDate.now())) {
            throw new IllegalArgumentException("This job is closed and can no longer be saved.");
        }
        savedJobIds.computeIfAbsent(user.id(), ignored -> new HashSet<>()).add(jobId);
    }

    @Override
    public void removeSavedJob(String userId, String jobId) {
        Set<String> saved = savedJobIds.get(requireUser(userId).id());
        if (saved != null) {
            saved.remove(jobId);
        }
    }

    @Override
    public Applicant submitApplication(String userId, String jobId, String coverLetter, String resumeUrl) {
        UserAccount user = requireUser(userId);
        Job job = requireJob(jobId);
        if (job.ownerId().equals(user.id())) {
            throw new IllegalArgumentException("You cannot apply to your own job post.");
        }
        if (job.isExpired(LocalDate.now())) {
            throw new IllegalArgumentException("The application deadline has passed.");
        }
        if (hasApplied(user.id(), job.id())) {
            throw new IllegalArgumentException("You have already applied for this job.");
        }
        String message = required(coverLetter, "Tell the employer why you are interested.");
        if (message.length() < 20) {
            throw new IllegalArgumentException("Application notes must be at least 20 characters.");
        }
        String resume = resumeUrl == null ? "" : resumeUrl.trim();
        validateOptionalUrl(resume);
        Candidate candidate = new Candidate(user.id(), user.fullName(), user.professionalTitle(),
            user.email(), splitSkills(user.skills()));
        Applicant applicant = new Applicant(UUID.randomUUID().toString(), job.id(), candidate,
            LocalDate.now().toString(), message, resume, ApplicationStatus.PENDING);
        applicants.add(applicant);
        return applicant;
    }

    @Override
    public Job createJob(String userId, JobDraft draft) {
        UserAccount owner = requireUser(userId);
        if (draft == null) {
            throw new IllegalArgumentException("Job details are required.");
        }
        String title = required(draft.title(), "Job title is required.");
        if (!WORK_MODES.contains(draft.mode()) || !JOB_TYPES.contains(draft.type())) {
            throw new IllegalArgumentException("Choose a supported work mode and job type.");
        }
        if (draft.hours() < 1 || draft.hours() > 24) {
            throw new IllegalArgumentException("Hours must be between 1 and 24 per day.");
        }
        String pay = required(draft.pay(), "Enter monthly pay or Negotiable.");
        String shift = required(draft.shift(), "Set a work shift.");
        validateShift(shift);
        LocalDate deadline = parseDeadline(draft.deadline());
        String skills = required(draft.skills(), "Add at least one skill or enter General.");
        Job job = new Job(UUID.randomUUID().toString(), owner.id(), title, owner.fullName(),
            draft.mode(), draft.type(), draft.hours(), pay, shift, deadline.toString(), skills);
        jobs.add(job);
        return job;
    }

    @Override
    public List<Applicant> applicants(String userId, String jobId) {
        Job job = requireOwnedJob(userId, jobId);
        return applicants.stream().filter(applicant -> applicant.jobId().equals(job.id()))
            .map(this::withCurrentStatus).toList();
    }

    @Override
    public Applicant updateApplicationStatus(String userId, String applicationId, ApplicationStatus status) {
        if (status == null || status == ApplicationStatus.PENDING) {
            throw new IllegalArgumentException("Choose Accepted or Rejected.");
        }
        Applicant applicant = applicants.stream().filter(row -> row.id().equals(applicationId)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Application was not found."));
        requireOwnedJob(userId, applicant.jobId());
        applicationStatuses.put(applicant.id(), status);
        return withCurrentStatus(applicant);
    }

    @Override
    public UserAccount updateProfile(String userId, ProfileUpdate profile) {
        UserAccount current = requireUser(userId);
        if (profile == null) {
            throw new IllegalArgumentException("Profile details are required.");
        }
        UserAccount updated = new UserAccount(current.id(), required(profile.fullName(), "Full name is required."),
            current.email(), clean(profile.professionalTitle()), clean(profile.university()),
            clean(profile.department()), clean(profile.skills()), clean(profile.bio()));
        usersById.put(updated.id(), updated);
        return updated;
    }

    private void registerDemoUser() {
        UserAccount demo = new UserAccount("demo-user", "Nosib Biswas", DEMO_EMAIL,
            "Frontend Developer", "Daffodil International University",
            "Computer Science & Engineering", "JavaScript, React, Next.js, HTML & CSS, MongoDB",
            "Frontend developer focused on building useful products and learning through real-world projects.");
        PasswordCredential credential = PasswordCredential.create(DEMO_PASSWORD);
        usersById.put(demo.id(), demo);
        userIdsByEmail.put(DEMO_EMAIL, demo.id());
        credentials.put(demo.id(), credential);
    }

    private UserAccount requireUser(String userId) {
        UserAccount user = usersById.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("Sign in to continue.");
        }
        return user;
    }

    private Job requireJob(String jobId) {
        return jobs.stream().filter(job -> job.id().equals(jobId)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Job was not found."));
    }

    private Job requireOwnedJob(String userId, String jobId) {
        UserAccount user = requireUser(userId);
        Job job = requireJob(jobId);
        if (!job.ownerId().equals(user.id())) {
            throw new IllegalArgumentException("You can only review applicants for your own job posts.");
        }
        return job;
    }

    private Applicant withCurrentStatus(Applicant applicant) {
        return new Applicant(applicant.id(), applicant.jobId(), applicant.candidate(), applicant.appliedAt(),
            applicant.coverLetter(), applicant.resumeUrl(),
            applicationStatuses.getOrDefault(applicant.id(), applicant.status()));
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static String required(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static List<String> splitSkills(String skills) {
        if (skills == null || skills.isBlank()) {
            return List.of();
        }
        return java.util.Arrays.stream(skills.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    private static void validateOptionalUrl(String value) {
        if (value.isBlank()) {
            return;
        }
        try {
            URI uri = URI.create(value);
            if (!("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                || uri.getHost() == null) {
                throw new IllegalArgumentException("Resume links must be complete http or https URLs.");
            }
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Resume links must be complete http or https URLs.", exception);
        }
    }

    private static void validateShift(String shift) {
        String[] times = shift.split(" – ", -1);
        if (times.length != 2) {
            throw new IllegalArgumentException("Set a start and end time for the shift.");
        }
        DateTimeFormatter format = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
        try {
            LocalTime start = LocalTime.parse(times[0], format);
            LocalTime end = LocalTime.parse(times[1], format);
            if (!end.isAfter(start)) {
                throw new IllegalArgumentException("Shift end time must be after its start time.");
            }
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Use a valid shift range, for example 4:00 PM – 6:00 PM.", exception);
        }
    }

    private static LocalDate parseDeadline(String value) {
        String text = required(value, "Choose an application deadline.");
        try {
            LocalDate deadline = LocalDate.parse(text);
            if (deadline.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Application deadline cannot be in the past.");
            }
            return deadline;
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Enter a valid application deadline.", exception);
        }
    }

    private record PasswordCredential(byte[] salt, byte[] hash) {
        static PasswordCredential create(String password) {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            return new PasswordCredential(salt, digest(password, salt));
        }

        boolean matches(String password) {
            return MessageDigest.isEqual(hash, digest(password, salt));
        }

        private static byte[] digest(String password, byte[] salt) {
            char[] chars = password.toCharArray();
            PBEKeySpec spec = new PBEKeySpec(chars, salt, PASSWORD_ITERATIONS, PASSWORD_KEY_BITS);
            try {
                return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            } catch (GeneralSecurityException exception) {
                throw new IllegalStateException("Password hashing is unavailable.", exception);
            } finally {
                spec.clearPassword();
                java.util.Arrays.fill(chars, '\0');
            }
        }
    }
}
