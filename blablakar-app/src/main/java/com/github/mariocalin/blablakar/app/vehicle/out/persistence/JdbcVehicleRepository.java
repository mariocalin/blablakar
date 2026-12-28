package com.github.mariocalin.blablakar.app.vehicle.out.persistence;

import static org.springframework.data.relational.core.query.Criteria.where;
import static org.springframework.data.relational.core.query.Query.query;

import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.vehicle.application.CreateVehicleError;
import com.github.mariocalin.blablakar.core.vehicle.application.VehicleRepository;
import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.jdbc.core.JdbcAggregateOperations;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(propagation = Propagation.MANDATORY)
public class JdbcVehicleRepository implements VehicleRepository {

  private final JdbcAggregateOperations jdbc;

  public JdbcVehicleRepository(final JdbcAggregateOperations jdbc) {
    this.jdbc = jdbc;
  }

  @Override
  public Result<Vehicle, CreateVehicleError> create(final Vehicle vehicle) {
    try {
      // Not save(): it updates the rows that already have an id
      jdbc.insert(VehicleRow.from(vehicle));
    } catch (final DuplicateKeyException e) {
      return Result.error(CreateVehicleError.LICENSE_PLATE_ALREADY_EXISTS);
    }
    return Result.ok(vehicle);
  }

  @Override
  public Optional<Vehicle> find(final VehicleId identifier) {
    return findBy("id", identifier.value());
  }

  @Override
  public Optional<Vehicle> findByLicensePlate(final LicensePlate licensePlate) {
    return findBy("licensePlate", licensePlate.value());
  }

  private Optional<Vehicle> findBy(final String property, final Object value) {
    return jdbc.findOne(query(where(property).is(value)), VehicleRow.class)
        .map(VehicleRow::toVehicle);
  }
}
