package org.example.trip;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;

public record Trip(
        String tripName,
        String startDate,
        String endDate,
        String startCity,
        String endCity,
        String modeOfTransport,
        double fare,
        Passenger passenger) {

    public Trip {
        requireText(tripName, "tripName");
        requireText(startCity, "startCity");
        requireText(endCity, "endCity");
        requireText(modeOfTransport, "modeOfTransport");
        Objects.requireNonNull(passenger, "passenger must not be null");

        LocalDate parsedStartDate = parseDate(startDate, "startDate");
        LocalDate parsedEndDate = parseDate(endDate, "endDate");
        if (parsedEndDate.isBefore(parsedStartDate)) {
            throw new IllegalArgumentException("endDate must not be before startDate");
        }
        if (!Double.isFinite(fare) || fare < 0) {
            throw new IllegalArgumentException("fare must be a non-negative finite value");
        }
    }

    private static void requireText(String value, String fieldName) {
        if (Objects.requireNonNull(value, fieldName + " must not be null").isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
    }

    private static LocalDate parseDate(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(fieldName + " must use ISO-8601 format (yyyy-MM-dd)", exception);
        }
    }
}

