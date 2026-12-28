package com.github.mariocalin.blablakar.app.vehicle.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.mariocalin.blablakar.app.shared.persistence.RepositoryTest;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.application.CreateVehicleError;
import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleModel;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleRegistrationDate;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleSeats;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;

@RepositoryTest
@Import(JdbcVehicleRepository.class)
class JdbcVehicleRepositoryIT {

  private static final UserId OWNER_ID = UserId.generate();

  @Autowired private JdbcVehicleRepository sut;
  @Autowired private JdbcClient jdbcClient;

  @BeforeEach
  void createOwner() {
    jdbcClient
        .sql("INSERT INTO users (id, email, username, password) VALUES (?, ?, ?, ?)")
        .params(OWNER_ID.value(), "jane@mail.com", "janedoe", "hash")
        .update();
  }

  @Test
  void a_created_vehicle_can_be_found() {
    final Vehicle vehicle = vehicle(OWNER_ID, "ES1234BCD");

    final var result = sut.create(vehicle);

    assertThat(result).isEqualTo(Result.ok(vehicle));
    assertThat(sut.find(vehicle.id())).contains(vehicle);
    assertThat(sut.findByLicensePlate(vehicle.licensePlate())).contains(vehicle);
  }

  @Test
  void a_vehicle_that_does_not_exist_is_not_found() {
    assertThat(sut.find(VehicleId.generate())).isEmpty();
    assertThat(sut.findByLicensePlate(LicensePlate.from("ES1234BCD"))).isEmpty();
  }

  @Test
  void two_vehicles_cannot_have_the_same_license_plate() {
    sut.create(vehicle(OWNER_ID, "ES1234BCD"));

    final var result = sut.create(vehicle(OWNER_ID, "ES1234BCD"));

    assertThat(result).isEqualTo(Result.error(CreateVehicleError.LICENSE_PLATE_ALREADY_EXISTS));
  }

  @Test
  void the_owner_of_a_vehicle_must_exist() {
    final Vehicle vehicle = vehicle(UserId.generate(), "ES1234BCD");

    assertThatThrownBy(() -> sut.create(vehicle))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "seats = 0",
        "registration_date = '1899-12-31'",
        "license_plate = 'es1234BCD'",
        "license_plate = 'ES1234BCA'"
      })
  void the_database_rejects_a_wrong_value(final String change) {
    sut.create(vehicle(OWNER_ID, "ES1234BCD"));

    assertThatThrownBy(() -> jdbcClient.sql("UPDATE vehicles SET " + change).update())
        .isInstanceOf(DataIntegrityViolationException.class)
        .hasMessageContaining("ck_vehicles_");
  }

  private static Vehicle vehicle(final UserId ownerId, final String licensePlate) {
    return new Vehicle(
        VehicleId.generate(),
        ownerId,
        VehicleModel.from("Dacia Sandero"),
        VehicleSeats.from(4),
        VehicleRegistrationDate.from(LocalDate.parse("2020-02-29")),
        LicensePlate.from(licensePlate));
  }
}
