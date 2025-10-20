package smart.parking.system.pricing;

import java.time.Duration;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import smart.parking.system.domain.Ticket;
import smart.parking.system.domain.enums.VehicleType;

@Slf4j
@Component
public class HourlyPricingStrategy implements PricingStrategy {

  private static final double HOURLY_RATE_MOTORCYCLE = 1.0;
  private static final double HOURLY_RATE_CAR = 2.0;
  private static final double HOURLY_RATE_TRUCK = 3.0;

  @Override
  public double calculateFee(Ticket ticket) {
    LocalDateTime exitTime =
        ticket.getExitTime() != null ? ticket.getExitTime() : LocalDateTime.now();
    Duration duration = Duration.between(ticket.getEntryTime(), exitTime);

    long minutes = duration.toMinutes();
    long hours = (minutes + 59) / 60;

    double hourlyRate = getHourlyRateForVehicle(ticket.getVehicle().getVehicleType());
    double fee = hours * hourlyRate;

    log.debug(
        "Calculated fee: {} hours * ${}/hour = ${} for vehicle {}",
        hours,
        hourlyRate,
        fee,
        ticket.getVehicle().getLicensePlate());

    return fee;
  }

  private double getHourlyRateForVehicle(VehicleType vehicleType) {
    return switch (vehicleType) {
      case MOTORCYCLE -> HOURLY_RATE_MOTORCYCLE;
      case CAR -> HOURLY_RATE_CAR;
      case TRUCK -> HOURLY_RATE_TRUCK;
    };
  }
}
