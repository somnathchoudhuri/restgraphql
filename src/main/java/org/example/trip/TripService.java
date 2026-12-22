package org.example.trip;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TripService {

	private final List<Trip> trips = List.of(
			new Trip(
					"Coastal Explorer",
					"2026-09-10",
					"2026-09-14",
					"San Francisco",
					"Los Angeles",
					"Train",
					189.50,
					new Passenger("Alex Morgan", 34, "Non-binary")),
			new Trip(
					"European Weekend",
					"2026-10-02",
					"2026-10-05",
					"Paris",
					"Rome",
					"Plane",
					320.00,
					new Passenger("Maya Patel", 29, "Female")),
			new Trip(
					"Mountain Escape",
					"2026-11-12",
					"2026-11-16",
					"Denver",
					"Aspen",
					"Bus",
					95.75,
					new Passenger("Liam Chen", 41, "Male"))
	);

	public List<Trip> findAll() {
		return trips;
	}

	public Optional<Trip> findByName(String tripName) {
		if (tripName == null || tripName.isBlank()) {
			return Optional.empty();
		}
		return trips.stream()
				.filter(trip -> trip.tripName().equalsIgnoreCase(tripName.trim()))
				.findFirst();
	}

	public List<Trip> findByStartCity(String startCity) {
		if (startCity == null || startCity.isBlank()) {
			return List.of();
		}
		return trips.stream()
				.filter(trip -> trip.startCity().equalsIgnoreCase(startCity.trim()))
				.toList();
	}
}

