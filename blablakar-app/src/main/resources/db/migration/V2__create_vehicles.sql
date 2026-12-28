-- The checks are the limits of VehicleSeats, VehicleRegistrationDate and LicensePlate.
CREATE TABLE vehicles (
    id                UUID         NOT NULL,
    owner_id          UUID         NOT NULL,
    model             VARCHAR(100) NOT NULL,
    seats             INT          NOT NULL,
    registration_date DATE         NOT NULL,
    license_plate     VARCHAR(9)   NOT NULL,
    CONSTRAINT pk_vehicles PRIMARY KEY (id),
    CONSTRAINT uk_vehicles_license_plate UNIQUE (license_plate),
    CONSTRAINT fk_vehicles_owner FOREIGN KEY (owner_id) REFERENCES users (id),
    CONSTRAINT ck_vehicles_seats CHECK (seats >= 1),
    CONSTRAINT ck_vehicles_registration_date CHECK (registration_date BETWEEN '1900-01-01' AND '9999-12-31'),
    CONSTRAINT ck_vehicles_license_plate CHECK (license_plate REGEXP '^[A-Z]{2}[0-9]{4}[B-DF-HJ-NP-TV-Z]{3}$')
) ENGINE = InnoDB
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_nopad_bin;
