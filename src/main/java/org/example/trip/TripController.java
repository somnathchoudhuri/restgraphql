package org.example.trip;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class TripController {

    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    @QueryMapping
    public List<Trip> trips() {
        return tripService.findAll();
    }

    @QueryMapping
    public Trip tripByName(@Argument String tripName) {
        return tripService.findByName(tripName).orElse(null);
    }

    @QueryMapping
    public List<Trip> tripsByStartCity(@Argument String startCity) {
        return tripService.findByStartCity(startCity);
    }
}

