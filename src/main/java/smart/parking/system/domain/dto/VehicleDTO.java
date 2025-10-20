package smart.parking.system.domain.dto;

import smart.parking.system.domain.enums.VehicleType;

public record VehicleDTO(String licensePlate, VehicleType vehicleType) {}
