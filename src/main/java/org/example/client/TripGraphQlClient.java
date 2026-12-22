package org.example.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.trip.Trip;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class TripGraphQlClient {

    private static final String TRIP_FIELDS = """
            tripName
            startDate
            endDate
            startCity
            endCity
            modeOfTransport
            fare
            passenger { name age gender }
            """;

    private final URI endpoint;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public TripGraphQlClient(String endpoint) {
        this(URI.create(Objects.requireNonNull(endpoint, "endpoint must not be null")),
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build(),
                new ObjectMapper());
    }

    TripGraphQlClient(URI endpoint, HttpClient httpClient, ObjectMapper objectMapper) {
        this.endpoint = requireHttpEndpoint(endpoint);
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient must not be null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
    }

    public List<Trip> findAll() throws IOException, InterruptedException {
        String query = "query { trips { " + TRIP_FIELDS + " } }";
        return readTripList(execute(query, Map.of()), "trips");
    }

    public Optional<Trip> findByName(String tripName) throws IOException, InterruptedException {
        requireSearchValue(tripName, "tripName");
        String query = "query FindTrip($tripName: String!) {"
                + " tripByName(tripName: $tripName) { " + TRIP_FIELDS + " } }";
        JsonNode result = execute(query, Map.of("tripName", tripName)).path("tripByName");
        return result.isMissingNode() || result.isNull()
                ? Optional.empty()
                : Optional.of(objectMapper.treeToValue(result, Trip.class));
    }

    public List<Trip> findByStartCity(String startCity) throws IOException, InterruptedException {
        requireSearchValue(startCity, "startCity");
        String query = "query FindTripsByCity($startCity: String!) {"
                + " tripsByStartCity(startCity: $startCity) { " + TRIP_FIELDS + " } }";
        return readTripList(execute(query, Map.of("startCity", startCity)), "tripsByStartCity");
    }

    private JsonNode execute(String query, Map<String, Object> variables)
            throws IOException, InterruptedException {
        String requestBody = objectMapper.writeValueAsString(new GraphQlRequest(query, variables));
        HttpRequest request = HttpRequest.newBuilder(endpoint)
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw exception;
        }

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new GraphQlClientException(
                    "GraphQL endpoint returned HTTP " + response.statusCode() + ": " + response.body());
        }

        JsonNode responseBody = objectMapper.readTree(response.body());
        JsonNode errors = responseBody.path("errors");
        if (errors.isArray() && !errors.isEmpty()) {
            throw new GraphQlClientException("GraphQL query failed: " + errors);
        }

        JsonNode data = responseBody.get("data");
        if (data == null || !data.isObject()) {
            throw new GraphQlClientException("GraphQL response does not contain a data object");
        }
        return data;
    }

    private List<Trip> readTripList(JsonNode data, String fieldName) throws IOException {
        JsonNode result = data.get(fieldName);
        if (result == null || !result.isArray()) {
            throw new GraphQlClientException("GraphQL field '" + fieldName + "' is not a list");
        }
        return List.copyOf(Arrays.asList(objectMapper.treeToValue(result, Trip[].class)));
    }

    private static URI requireHttpEndpoint(URI endpoint) {
        Objects.requireNonNull(endpoint, "endpoint must not be null");
        if (!("http".equalsIgnoreCase(endpoint.getScheme())
                || "https".equalsIgnoreCase(endpoint.getScheme())) || endpoint.getHost() == null) {
            throw new IllegalArgumentException("endpoint must be an absolute HTTP(S) URI");
        }
        return endpoint;
    }

    private static void requireSearchValue(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
    }

    private record GraphQlRequest(String query, Map<String, Object> variables) {
    }

    public static class GraphQlClientException extends RuntimeException {
        public GraphQlClientException(String message) {
            super(message);
        }
    }
}

