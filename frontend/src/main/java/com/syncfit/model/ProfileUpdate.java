package com.syncfit.model;

public record ProfileUpdate(
    String fullName,
    String professionalTitle,
    String university,
    String department,
    String skills,
    String bio
) {}
