-- The date is in UTC.
-- vehicle_id has no foreign key: a vehicle can be deleted when it has no pending trips (VEH-3.2), and its other trips
-- stay.
-- The checks are the limits of TripSeats, Location and TripStatus. DATETIME already limits the year to 9999, as TripDate.
CREATE TABLE trips (
    id                    UUID         NOT NULL,
    owner_id              UUID         NOT NULL,
    vehicle_id            UUID         NOT NULL,
    name                  VARCHAR(200) NOT NULL,
    date                  DATETIME(6)  NOT NULL,
    origin_latitude       DOUBLE       NOT NULL,
    origin_longitude      DOUBLE       NOT NULL,
    destination_latitude  DOUBLE       NOT NULL,
    destination_longitude DOUBLE       NOT NULL,
    seats                 INT          NOT NULL,
    status                VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_trips PRIMARY KEY (id),
    CONSTRAINT fk_trips_owner FOREIGN KEY (owner_id) REFERENCES users (id),
    CONSTRAINT ck_trips_origin_latitude CHECK (origin_latitude BETWEEN -90 AND 90),
    CONSTRAINT ck_trips_origin_longitude CHECK (origin_longitude BETWEEN -180 AND 180),
    CONSTRAINT ck_trips_destination_latitude CHECK (destination_latitude BETWEEN -90 AND 90),
    CONSTRAINT ck_trips_destination_longitude CHECK (destination_longitude BETWEEN -180 AND 180),
    CONSTRAINT ck_trips_seats CHECK (seats >= 1),
    CONSTRAINT ck_trips_status CHECK (status IN ('PENDING', 'COMPLETED')),
    INDEX ix_trips_vehicle (vehicle_id)
) ENGINE = InnoDB
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_nopad_bin;
