package com.syncfit.model;

import java.time.LocalDate;

public record Job(
    String id,
    String ownerId,
    String title,
    String company,
    String mode,
    String type,
    int hours,
    String pay,
    String shift,
    String deadline,
    String skills
) {
    public boolean isExpired(LocalDate today) {
        return LocalDate.parse(deadline).isBefore(today);
    }
}
