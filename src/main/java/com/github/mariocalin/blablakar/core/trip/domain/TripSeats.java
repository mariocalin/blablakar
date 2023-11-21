package com.github.mariocalin.blablakar.core.trip.domain;

import com.github.mariocalin.blablakar.core.user.domain.UserId;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import static com.github.mariocalin.blablakar.core.trip.domain.TripSeatRequest.TripSeatRequestStatus.ACCEPTED;

public class TripSeats {
    private final Integer availableSeats;
    private final Set<TripSeatRequest> requests;

    private TripSeats(final Integer availableSeats) {
        this.availableSeats = Objects.requireNonNull(availableSeats);
        this.requests = new HashSet<>();
    }

    public static TripSeats fromAvailableSeats(final int availableSeats) {
        if (availableSeats < 0) {
            throw new IllegalArgumentException("Available Seats must be greater than 0");
        }

        return new TripSeats(availableSeats);
    }

    Integer getCountAvailableSeats() {
        return Math.toIntExact(availableSeats - this.requests.stream().filter(req -> req.status().equals(ACCEPTED)).count());
    }

    public void requestForASeat(final UserId userRequestingSeat, final LocalDateTime requestDate) {
        this.requests.add(new TripSeatRequest(userRequestingSeat, requestDate, TripSeatRequest.TripSeatRequestStatus.REQUESTED));
    }
}
