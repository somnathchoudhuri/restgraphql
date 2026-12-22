package org.example.trip;

import java.util.Objects;

public record Passenger(String name, int age, String gender) {

    public Passenger {
        if (Objects.requireNonNull(name, "name must not be null").isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (age < 0) {
            throw new IllegalArgumentException("age must not be negative");
        }
        if (Objects.requireNonNull(gender, "gender must not be null").isBlank()) {
            throw new IllegalArgumentException("gender must not be blank");
        }
    }
}

