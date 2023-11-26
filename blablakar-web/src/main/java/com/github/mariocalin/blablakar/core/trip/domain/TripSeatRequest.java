package com.github.mariocalin.blablakar.core.trip.domain;

import com.github.mariocalin.blablakar.core.user.domain.UserId;

import java.time.LocalDateTime;

public class TripSeatRequest {

    private final UserId userId;
    private final LocalDateTime requestDate;
    private final TripSeatRequestStatus status;


    public TripSeatRequest(final UserId userId, final LocalDateTime requestDate, final TripSeatRequestStatus status) {
        this.userId = userId;
        this.requestDate = requestDate;
        this.status = status;
    }

    public TripSeatRequestStatus status() {
        return status;
    }

    public UserId userId() {
        return userId;
    }

    public LocalDateTime requestDate() {
        return requestDate;
    }

    public enum TripSeatRequestStatus {
        REQUESTED, REJECTED, ACCEPTED
    }
}
