package com.syncfit.model;

public record Applicant(
    String id,
    String jobId,
    Candidate candidate,
    String appliedAt,
    String coverLetter,
    String resumeUrl,
    ApplicationStatus status
) {}
