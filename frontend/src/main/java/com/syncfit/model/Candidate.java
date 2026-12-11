package com.syncfit.model;

import java.util.List;

public record Candidate(String id, String name, String headline, String email, List<String> skills) {}
