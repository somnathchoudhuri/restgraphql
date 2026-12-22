package org.example.client;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Arrays;

public final class TripGraphQlClientMain {

    private static final String DEFAULT_ENDPOINT = "http://localhost:8080/graphql";

    private TripGraphQlClientMain() {
    }

    public static void main(String[] args) throws Exception {
        String endpoint = System.getProperty(
                "trip.graphql.url",
                System.getenv().getOrDefault("TRIP_GRAPHQL_URL", DEFAULT_ENDPOINT));
        TripGraphQlClient client = new TripGraphQlClient(endpoint);

        String command = args.length == 0 ? "all" : args[0].toLowerCase();
        Object result = switch (command) {
            case "all" -> {
                requireNoAdditionalArguments(args);
                yield client.findAll();
            }
            case "name" -> client.findByName(requireValue(args, "name <trip name>")).orElse(null);
            case "city" -> client.findByStartCity(requireValue(args, "city <start city>"));
            default -> throw new IllegalArgumentException(
                    "Unknown command '" + args[0] + "'. Expected: all, name, or city");
        };

        ObjectMapper objectMapper = new ObjectMapper();
        System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(result));
    }

    private static String requireValue(String[] args, String usage) {
        if (args.length < 2) {
            throw new IllegalArgumentException("Missing value. Usage: " + usage);
        }
        String value = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        if (value.isBlank()) {
            throw new IllegalArgumentException("Value must not be blank. Usage: " + usage);
        }
        return value;
    }

    private static void requireNoAdditionalArguments(String[] args) {
        if (args.length > 1) {
            throw new IllegalArgumentException("Unexpected arguments. Usage: all");
        }
    }
}

