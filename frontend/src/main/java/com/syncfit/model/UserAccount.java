package com.syncfit.model;

public record UserAccount(
    String id,
    String fullName,
    String email,
    String professionalTitle,
    String university,
    String department,
    String skills,
    String bio
) {}
