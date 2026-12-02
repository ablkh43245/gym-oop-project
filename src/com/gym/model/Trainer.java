package com.gym.model;

import java.util.Locale;

public class Trainer implements Identifiable {
    private final String id;
    private String name;
    private String specialization;
    private double rating;

    public Trainer(String id, String name, String specialization, double rating) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Trainer ID cannot be blank.");
        }
        this.id = id.trim();
        setName(name);
        setSpecialization(specialization);
        setRating(rating);
    }

    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Trainer name cannot be blank.");
        }
        this.name = name.trim().replace(";", "");
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        if (specialization == null || specialization.isBlank()) {
            throw new IllegalArgumentException("Specialization cannot be blank.");
        }
        this.specialization = specialization.trim().replace(";", "");
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        if (rating < 1.0 || rating > 5.0) {
            throw new IllegalArgumentException("Rating must be between 1.0 and 5.0.");
        }
        this.rating = rating;
    }

    public String toCsvLine() {
        return String.format(Locale.US, "%s;%s;%s;%.2f", id, name, specialization, rating);
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s | %s | Spec: %s | Rating: %.1f/5.0",
                id, name, specialization, rating);
    }
}
