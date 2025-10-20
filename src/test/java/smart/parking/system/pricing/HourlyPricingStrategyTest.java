package smart.parking.system.pricing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import smart.parking.system.domain.Ticket;
import smart.parking.system.domain.Vehicle;
import smart.parking.system.domain.enums.VehicleType;

@ExtendWith(MockitoExtension.class)
class HourlyPricingStrategyTest {

  private final HourlyPricingStrategy pricingStrategy = new HourlyPricingStrategy();

  @Test
  void shouldCalculateFeeForCar() {
    Ticket ticket = mock(Ticket.class);
    Vehicle vehicle = mock(Vehicle.class);

    when(ticket.getVehicle()).thenReturn(vehicle);
    when(vehicle.getVehicleType()).thenReturn(VehicleType.CAR);
    when(ticket.getEntryTime()).thenReturn(LocalDateTime.now().minusHours(3));
    when(ticket.getExitTime()).thenReturn(LocalDateTime.now());

    double fee = pricingStrategy.calculateFee(ticket);

    assertThat(fee).isEqualTo(6.0);
  }

  @Test
  void shouldRoundUpToNextHour() {
    Ticket ticket = mock(Ticket.class);
    Vehicle vehicle = mock(Vehicle.class);

    when(ticket.getVehicle()).thenReturn(vehicle);
    when(vehicle.getVehicleType()).thenReturn(VehicleType.MOTORCYCLE);
    when(ticket.getEntryTime()).thenReturn(LocalDateTime.now().minusMinutes(61));
    when(ticket.getExitTime()).thenReturn(LocalDateTime.now());

    double fee = pricingStrategy.calculateFee(ticket);

    assertThat(fee).isEqualTo(2.0);
  }
}
