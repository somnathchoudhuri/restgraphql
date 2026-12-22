package org.example.client;

import org.example.trip.Trip;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TripGraphQlClientIntegrationTest {

    @LocalServerPort
    private int port;

    private TripGraphQlClient client;

    @BeforeEach
    void createClient() {
        client = new TripGraphQlClient("http://localhost:" + port + "/graphql");
    }

    @Test
    void retrievesAllTripsAsTypedObjects() throws Exception {
        List<Trip> trips = client.findAll();

        assertThat(trips).hasSize(3);
        assertThat(trips.getFirst().tripName()).isEqualTo("Coastal Explorer");
        assertThat(trips.getFirst().passenger().name()).isEqualTo("Alex Morgan");
    }

    @Test
    void retrievesTripByNameAndHandlesNoMatch() throws Exception {
        Optional<Trip> matching = client.findByName(" european WEEKEND ");
        Optional<Trip> missing = client.findByName("Unknown");

        assertThat(matching).isPresent().get()
                .extracting(Trip::tripName)
                .isEqualTo("European Weekend");
        assertThat(missing).isEmpty();
    }

    @Test
    void retrievesTripsByStartCityAndHandlesNoMatch() throws Exception {
        List<Trip> matching = client.findByStartCity(" san FRANCISCO ");
        List<Trip> missing = client.findByStartCity("Unknown");

        assertThat(matching).singleElement()
                .extracting(Trip::startCity)
                .isEqualTo("San Francisco");
        assertThat(missing).isEmpty();
    }

    @Test
    void rejectsBlankSearchValuesBeforeSendingARequest() {
        assertThatIllegalArgumentException().isThrownBy(() -> client.findByName(" "));
        assertThatIllegalArgumentException().isThrownBy(() -> client.findByStartCity(" "));
    }

    @Test
    void commandLineDefaultsToAllTripsWhenNoArgumentsAreProvided() throws Exception {
        String previousEndpoint = System.getProperty("trip.graphql.url");
        PrintStream previousOutput = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setProperty("trip.graphql.url", "http://localhost:" + port + "/graphql");
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            TripGraphQlClientMain.main(new String[0]);
        } finally {
            System.setOut(previousOutput);
            if (previousEndpoint == null) {
                System.clearProperty("trip.graphql.url");
            } else {
                System.setProperty("trip.graphql.url", previousEndpoint);
            }
        }

        assertThat(output.toString(StandardCharsets.UTF_8))
                .contains("Coastal Explorer", "European Weekend", "Mountain Escape");
    }

    @Test
    void commandLineRejectsArgumentsAfterAllCommand() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> TripGraphQlClientMain.main(new String[]{"all", "extra"}))
                .withMessage("Unexpected arguments. Usage: all");
    }
}

