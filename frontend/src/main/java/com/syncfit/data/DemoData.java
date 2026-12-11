package com.syncfit.data;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.syncfit.model.Applicant;
import com.syncfit.model.Job;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

public final class DemoData {
    private static final Gson GSON = new Gson();
    private static final Type APPLICANTS_TYPE = new TypeToken<List<Applicant>>() {}.getType();
    private static final Type JOBS_TYPE = new TypeToken<List<Job>>() {}.getType();

    private DemoData() {}

    public static List<Applicant> loadApplicants() {
        return load("/data/applicants.json", APPLICANTS_TYPE, "applicant");
    }

    public static List<Job> loadJobs() {
        return load("/data/jobs.json", JOBS_TYPE, "job");
    }

    private static <T> List<T> load(String path, Type type, String label) {
        InputStream resource = DemoData.class.getResourceAsStream(path);
        if (resource == null) {
            throw new IllegalStateException("Missing demo " + label + " data: " + path);
        }

        try (InputStream input = resource;
             InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            List<T> records = GSON.fromJson(reader, type);
            return List.copyOf(Objects.requireNonNull(records, "Demo " + label + " data is empty."));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read demo " + label + " data.", e);
        }
    }
}
