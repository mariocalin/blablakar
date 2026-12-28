-- The date is in UTC.
-- The primary key allows only one request for each user and trip (TRP-4.3).
CREATE TABLE trip_seat_requests (
    trip_id      UUID        NOT NULL,
    user_id      UUID        NOT NULL,
    request_date DATETIME(6) NOT NULL,
    status       VARCHAR(20) NOT NULL,
    CONSTRAINT pk_trip_seat_requests PRIMARY KEY (trip_id, user_id),
    CONSTRAINT fk_trip_seat_requests_trip FOREIGN KEY (trip_id) REFERENCES trips (id),
    CONSTRAINT fk_trip_seat_requests_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT ck_trip_seat_requests_status CHECK (status IN ('REQUESTED', 'REJECTED', 'ACCEPTED'))
) ENGINE = InnoDB
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_nopad_bin;
