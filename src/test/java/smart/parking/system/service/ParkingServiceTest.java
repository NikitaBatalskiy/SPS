package smart.parking.system.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import smart.parking.system.domain.*;
import smart.parking.system.domain.dto.TicketDTO;
import smart.parking.system.domain.enums.*;
import smart.parking.system.mapper.ParkingMapper;
import smart.parking.system.pricing.PricingStrategy;
import smart.parking.system.pricing.PricingStrategyFactory;
import smart.parking.system.repository.ParkingSlotRepository;
import smart.parking.system.repository.TicketRepository;
import smart.parking.system.repository.VehicleRepository;

@ExtendWith(MockitoExtension.class)
class ParkingServiceTest {

  @Mock private TicketRepository ticketRepository;

  @Mock private VehicleRepository vehicleRepository;

  @Mock private ParkingSlotRepository parkingSlotRepository;

  @Mock private PricingStrategy pricingStrategy;

  @Mock private PricingStrategyFactory pricingStrategyFactory;

  @Mock private ParkingMapper parkingMapper;

  @Mock private VehicleFactory vehicleFactory;

  @InjectMocks private ParkingService parkingService;

  @Test
  void shouldCheckInVehicleSuccessfully() {
    String licensePlate = "ABC123";
    VehicleType vehicleType = VehicleType.CAR;
    Long parkingLotId = 1L;
    PricingType pricingType = PricingType.HOURLY;

    Vehicle vehicle = new Vehicle(licensePlate, vehicleType);
    ParkingSlot availableSlot = new ParkingSlot();
    availableSlot.setId(1L);
    availableSlot.setSlotNumber("A-001");
    availableSlot.setSlotType(SlotType.COMPACT);
    availableSlot.setStatus(SlotStatus.AVAILABLE);

    Level level = new Level();
    level.setId(1L);
    level.setName("Ground Floor");
    availableSlot.setLevel(level);

    Ticket ticket = new Ticket();
    ticket.setId(1L);
    ticket.setTicketNumber("TKT-123456");
    ticket.setVehicle(vehicle);
    ticket.setParkingSlot(availableSlot);
    ticket.setEntryTime(LocalDateTime.now());
    ticket.setStatus(TicketStatus.ACTIVE);
    ticket.setPricingType(pricingType);

    TicketDTO ticketDTO =
        new TicketDTO(
            1L,
            "TKT-123456",
            licensePlate,
            vehicleType,
            1L,
            "A-001",
            SlotType.COMPACT,
            1L,
            LocalDateTime.now(),
            null,
            "Active session",
            pricingType,
            null);

    when(vehicleRepository.findByLicensePlate(licensePlate)).thenReturn(Optional.empty());
    when(vehicleFactory.createVehicle(licensePlate, vehicleType)).thenReturn(vehicle);
    when(vehicleRepository.save(vehicle)).thenReturn(vehicle);
    when(parkingSlotRepository.findAvailableSlotsByParkingLotAndType(
            parkingLotId, SlotType.COMPACT))
        .thenReturn(List.of(availableSlot));
    when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);
    when(parkingMapper.toTicketDTO(ticket)).thenReturn(ticketDTO);

    TicketDTO result =
        parkingService.checkInVehicle(licensePlate, vehicleType, parkingLotId, pricingType);

    assertThat(result).isNotNull();
    assertThat(result.licensePlate()).isEqualTo(licensePlate);
    assertThat(result.slotNumber()).isEqualTo("A-001");
    verify(parkingSlotRepository).save(availableSlot);
    verify(parkingMapper).toTicketDTO(ticket);
  }

  @Test
  void shouldCheckOutVehicleSuccessfully() {
    String ticketNumber = "TKT-123456";

    Vehicle vehicle = new Vehicle("ABC123", VehicleType.CAR);

    ParkingSlot slot = new ParkingSlot();
    slot.setId(1L);
    slot.setSlotNumber("A-001");
    slot.setStatus(SlotStatus.UNAVAILABLE);

    Level level = new Level();
    level.setId(1L);
    slot.setLevel(level);

    Ticket ticket = new Ticket();
    ticket.setId(1L);
    ticket.setTicketNumber(ticketNumber);
    ticket.setStatus(TicketStatus.ACTIVE);
    ticket.setEntryTime(LocalDateTime.now().minusHours(2));
    ticket.setVehicle(vehicle);
    ticket.setParkingSlot(slot);
    ticket.setPricingType(PricingType.HOURLY);

    Ticket completedTicket = new Ticket();
    completedTicket.setId(1L);
    completedTicket.setTicketNumber(ticketNumber);
    completedTicket.setStatus(TicketStatus.COMPLETED);
    completedTicket.setEntryTime(ticket.getEntryTime());
    completedTicket.setExitTime(LocalDateTime.now());
    completedTicket.setVehicle(vehicle);
    completedTicket.setParkingSlot(slot);
    completedTicket.setCalculatedFee(4.0);
    completedTicket.setPricingType(PricingType.HOURLY);

    TicketDTO ticketDTO =
        new TicketDTO(
            1L,
            ticketNumber,
            "ABC123",
            VehicleType.CAR,
            1L,
            "A-001",
            SlotType.COMPACT,
            1L,
            completedTicket.getEntryTime(),
            completedTicket.getExitTime(),
            "2 hours",
            PricingType.HOURLY,
            4.0);

    when(ticketRepository.findByTicketNumber(ticketNumber)).thenReturn(Optional.of(ticket));
    when(pricingStrategyFactory.getStrategy(PricingType.HOURLY)).thenReturn(pricingStrategy);
    when(pricingStrategy.calculateFee(ticket)).thenReturn(4.0);
    when(ticketRepository.save(any(Ticket.class))).thenReturn(completedTicket);
    when(parkingMapper.toTicketDTO(completedTicket)).thenReturn(ticketDTO);

    TicketDTO result = parkingService.checkOutVehicle(ticketNumber);

    assertThat(result).isNotNull();
    assertThat(result.calculatedFee()).isEqualTo(4.0);
    verify(pricingStrategyFactory).getStrategy(PricingType.HOURLY);
    verify(pricingStrategy).calculateFee(ticket);
    verify(parkingMapper).toTicketDTO(completedTicket);
  }

  @Test
  void shouldThrowExceptionWhenNoAvailableSlots() {
    String licensePlate = "ABC123";
    VehicleType vehicleType = VehicleType.TRUCK;
    Long parkingLotId = 1L;

    when(vehicleRepository.findByLicensePlate(licensePlate)).thenReturn(Optional.empty());
    when(vehicleFactory.createVehicle(licensePlate, vehicleType))
        .thenReturn(new Vehicle(licensePlate, vehicleType));
    when(vehicleRepository.save(any(Vehicle.class)))
        .thenReturn(new Vehicle(licensePlate, vehicleType));
    when(parkingSlotRepository.findAvailableSlotsByParkingLotAndType(parkingLotId, SlotType.LARGE))
        .thenReturn(List.of());

    assertThatThrownBy(
            () ->
                parkingService.checkInVehicle(
                    licensePlate, vehicleType, parkingLotId, PricingType.HOURLY))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("No available slots for vehicle type: TRUCK");
  }

  @Test
  void shouldCheckOutVehicleByLicensePlate() {
    String licensePlate = "ABC123";

    Vehicle vehicle = new Vehicle(licensePlate, VehicleType.CAR);

    ParkingSlot slot = new ParkingSlot();
    slot.setId(1L);
    slot.setSlotNumber("A-001");
    slot.setStatus(SlotStatus.UNAVAILABLE);

    Level level = new Level();
    level.setId(1L);
    slot.setLevel(level);

    Ticket activeTicket = new Ticket();
    activeTicket.setId(1L);
    activeTicket.setTicketNumber("TKT-123456");
    activeTicket.setStatus(TicketStatus.ACTIVE);
    activeTicket.setEntryTime(LocalDateTime.now().minusHours(1));
    activeTicket.setVehicle(vehicle);
    activeTicket.setParkingSlot(slot);
    activeTicket.setPricingType(PricingType.HOURLY);

    Ticket completedTicket = new Ticket();
    completedTicket.setId(1L);
    completedTicket.setTicketNumber("TKT-123456");
    completedTicket.setStatus(TicketStatus.COMPLETED);
    completedTicket.setEntryTime(activeTicket.getEntryTime());
    completedTicket.setExitTime(LocalDateTime.now());
    completedTicket.setVehicle(vehicle);
    completedTicket.setParkingSlot(slot);
    completedTicket.setCalculatedFee(2.0);
    completedTicket.setPricingType(PricingType.HOURLY);

    TicketDTO ticketDTO =
        new TicketDTO(
            1L,
            "TKT-123456",
            licensePlate,
            VehicleType.CAR,
            1L,
            "A-001",
            SlotType.COMPACT,
            1L,
            completedTicket.getEntryTime(),
            completedTicket.getExitTime(),
            "1 hour",
            PricingType.HOURLY,
            2.0);

    when(ticketRepository.findByVehicleLicensePlateAndStatus(licensePlate, TicketStatus.ACTIVE))
        .thenReturn(Optional.of(activeTicket));
    when(ticketRepository.findByTicketNumber("TKT-123456")).thenReturn(Optional.of(activeTicket));
    when(pricingStrategyFactory.getStrategy(PricingType.HOURLY)).thenReturn(pricingStrategy);
    when(pricingStrategy.calculateFee(activeTicket)).thenReturn(2.0);
    when(ticketRepository.save(any(Ticket.class))).thenReturn(completedTicket);
    when(parkingMapper.toTicketDTO(completedTicket)).thenReturn(ticketDTO);

    TicketDTO result = parkingService.checkOutVehicleByLicensePlate(licensePlate);

    assertThat(result).isNotNull();
    assertThat(result.licensePlate()).isEqualTo(licensePlate);
    assertThat(result.calculatedFee()).isEqualTo(2.0);
    verify(ticketRepository).findByVehicleLicensePlateAndStatus(licensePlate, TicketStatus.ACTIVE);
    verify(ticketRepository).findByTicketNumber("TKT-123456");
    verify(pricingStrategyFactory).getStrategy(PricingType.HOURLY);
  }
}
