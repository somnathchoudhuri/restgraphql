package org.example.trip;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TripGraphQlIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void retrievesAllTripsAndNestedPassengers() throws Exception {
        String request = """
                {"query":"{ trips { tripName startDate endDate startCity endCity modeOfTransport fare passenger { name age gender } } }"}
                """;

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.trips.length()").value(3))
                .andExpect(jsonPath("$.data.trips[0].tripName").value("Coastal Explorer"))
                .andExpect(jsonPath("$.data.trips[0].startDate").value("2026-09-10"))
                .andExpect(jsonPath("$.data.trips[0].endDate").value("2026-09-14"))
                .andExpect(jsonPath("$.data.trips[0].startCity").value("San Francisco"))
                .andExpect(jsonPath("$.data.trips[0].endCity").value("Los Angeles"))
                .andExpect(jsonPath("$.data.trips[0].modeOfTransport").value("Train"))
                .andExpect(jsonPath("$.data.trips[0].fare").value(189.5))
                .andExpect(jsonPath("$.data.trips[0].passenger.name").value("Alex Morgan"))
                .andExpect(jsonPath("$.data.trips[0].passenger.age").value(34))
                .andExpect(jsonPath("$.data.trips[0].passenger.gender").value("Non-binary"));
    }

    @Test
    void retrievesTripByNameCaseInsensitively() throws Exception {
        String request = """
                {"query":"query($name: String!) { tripByName(tripName: $name) { tripName passenger { name } } }","variables":{"name":" european weekend "}}
                """;

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.tripByName.tripName").value("European Weekend"))
                .andExpect(jsonPath("$.data.tripByName.passenger.name").value("Maya Patel"));
    }

    @Test
    void returnsNullWhenTripDoesNotExist() throws Exception {
        String request = """
                {"query":"query($name: String!) { tripByName(tripName: $name) { tripName } }","variables":{"name":"Unknown"}}
                """;

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.tripByName").value((Object) null));
    }

    @Test
    void retrievesTripsByStartCityUsingLiteralValues() throws Exception {
        String query = """
                {
                  matching: tripsByStartCity(startCity: " san FRANCISCO ") {
                    tripName
                    startCity
                    passenger { name }
                  }
                  missing: tripsByStartCity(startCity: "Unknown") { tripName }
                }
                """;
        String request = objectMapper.writeValueAsString(Map.of("query", query));

        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.matching.length()").value(1))
                .andExpect(jsonPath("$.data.matching[0].tripName").value("Coastal Explorer"))
                .andExpect(jsonPath("$.data.matching[0].startCity").value("San Francisco"))
                .andExpect(jsonPath("$.data.matching[0].passenger.name").value("Alex Morgan"))
                .andExpect(jsonPath("$.data.missing.length()").value(0));
    }
}

