package com.github.mariocalin.blablakar.core.vehicle.application.command;

public enum CreateVehicleCommandHandlerError {
    LICENSE_PLATE_ALREADY_EXISTS("License plate already exists"), OWNER_DOES_NOT_EXISTS("Owner does not exists");

    private final String value;

    CreateVehicleCommandHandlerError(final String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }
}
