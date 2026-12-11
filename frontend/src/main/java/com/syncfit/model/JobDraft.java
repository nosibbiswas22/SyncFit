package com.syncfit.model;

public record JobDraft(
    String title,
    String mode,
    String type,
    int hours,
    String pay,
    String shift,
    String deadline,
    String skills
) {}
