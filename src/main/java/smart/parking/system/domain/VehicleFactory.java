package smart.parking.system.domain;

import org.springframework.stereotype.Component;
import smart.parking.system.domain.enums.VehicleType;

@Component
public class VehicleFactory {

  public Vehicle createVehicle(String licensePlate, VehicleType vehicleType) {
    return switch (vehicleType) {
      case CAR -> new Vehicle(licensePlate, VehicleType.CAR);
      case TRUCK -> new Vehicle(licensePlate, VehicleType.TRUCK);
      case MOTORCYCLE -> new Vehicle(licensePlate, VehicleType.MOTORCYCLE);
    };
  }

  public Vehicle createCar(String licensePlate) {
    return new Vehicle(licensePlate, VehicleType.CAR);
  }

  public Vehicle createTruck(String licensePlate) {
    return new Vehicle(licensePlate, VehicleType.TRUCK);
  }

  public Vehicle createMotorcycle(String licensePlate) {
    return new Vehicle(licensePlate, VehicleType.MOTORCYCLE);
  }
}
