package com.github.mariocalin.blablakar.app.trip.out.persistence;

import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.domain.Location;
import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import com.github.mariocalin.blablakar.core.trip.domain.TripDate;
import com.github.mariocalin.blablakar.core.trip.domain.TripId;
import com.github.mariocalin.blablakar.core.trip.domain.TripName;
import com.github.mariocalin.blablakar.core.trip.domain.TripSeats;
import com.github.mariocalin.blablakar.core.trip.domain.TripStatus;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A row of the table of trips. The date has no offset, so that the time zone of the session does not
 * change it: it is always in UTC, as {@code TripDate}.
 */
@Table("trips")
record TripRow(
    @Id UUID id,
    UUID ownerId,
    UUID vehicleId,
    String name,
    LocalDateTime date,
    double originLatitude,
    double originLongitude,
    double destinationLatitude,
    double destinationLongitude,
    int seats,
    String status,
    @MappedCollection(idColumn = "trip_id") Set<TripSeatRequestRow> requests) {

  static TripRow from(final Trip trip) {
    return new TripRow(
        trip.tripId().value(),
        trip.ownerId().value(),
        trip.vehicleId().value(),
        trip.name().value(),
        trip.date().value().toLocalDateTime(),
        trip.origin().latitude(),
        trip.origin().longitude(),
        trip.destination().latitude(),
        trip.destination().longitude(),
        trip.tripSeats().maxSeats(),
        trip.status().name(),
        trip.tripSeats().requests().stream()
            .map(TripSeatRequestRow::from)
            .collect(Collectors.toUnmodifiableSet()));
  }

  Trip toTrip() {
    return new Trip(
        new TripId(id),
        new UserId(ownerId),
        new VehicleId(vehicleId),
        TripName.from(name),
        TripDate.from(date.atOffset(ZoneOffset.UTC)),
        new Location(originLatitude, originLongitude),
        new Location(destinationLatitude, destinationLongitude),
        new TripSeats(
            seats,
            requests.stream()
                .map(TripSeatRequestRow::toTripSeatRequest)
                .collect(Collectors.toUnmodifiableSet())),
        TripStatus.valueOf(status));
  }
}
