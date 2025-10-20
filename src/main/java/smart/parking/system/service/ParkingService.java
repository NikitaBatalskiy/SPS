package smart.parking.system.service;

import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import smart.parking.system.domain.ParkingSlot;
import smart.parking.system.domain.Ticket;
import smart.parking.system.domain.Vehicle;
import smart.parking.system.domain.VehicleFactory;
import smart.parking.system.domain.dto.TicketDTO;
import smart.parking.system.domain.enums.*;
import smart.parking.system.mapper.ParkingMapper;
import smart.parking.system.pricing.PricingStrategy;
import smart.parking.system.pricing.PricingStrategyFactory;
import smart.parking.system.repository.ParkingSlotRepository;
import smart.parking.system.repository.TicketRepository;
import smart.parking.system.repository.VehicleRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ParkingService {

  private final TicketRepository ticketRepository;
  private final VehicleRepository vehicleRepository;
  private final ParkingSlotRepository parkingSlotRepository;
  private final PricingStrategyFactory pricingStrategyFactory;
  private final ParkingMapper parkingMapper;
  private final VehicleFactory vehicleFactory;

  @Transactional
  public TicketDTO checkInVehicle(
      String licensePlate, VehicleType vehicleType, Long parkingLotId, PricingType pricingType) {
    Vehicle vehicle =
        vehicleRepository
            .findByLicensePlate(licensePlate)
            .orElseGet(
                () ->
                    vehicleRepository.save(
                        vehicleFactory.createVehicle(licensePlate, vehicleType)));

    SlotType requiredSlotType = determineSlotTypeForVehicle(vehicleType);

    ParkingSlot availableSlot =
        parkingSlotRepository
            .findAvailableSlotsByParkingLotAndType(parkingLotId, requiredSlotType)
            .stream()
            .findFirst()
            .orElseThrow(
                () ->
                    new IllegalStateException(
                        "No available slots for vehicle type: " + vehicleType));

    availableSlot.setStatus(SlotStatus.UNAVAILABLE);
    parkingSlotRepository.save(availableSlot);

    Ticket ticket = new Ticket();
    ticket.setTicketNumber(generateTicketNumber());
    ticket.setVehicle(vehicle);
    ticket.setParkingSlot(availableSlot);
    ticket.setEntryTime(LocalDateTime.now());
    ticket.setStatus(TicketStatus.ACTIVE);
    ticket.setPricingType(Optional.ofNullable(pricingType).orElse(PricingType.HOURLY));

    Ticket savedTicket = ticketRepository.save(ticket);
    log.info(
        "Vehicle {} checked in to slot {}, ticket: {}",
        licensePlate,
        availableSlot.getSlotNumber(),
        savedTicket.getTicketNumber());

    return parkingMapper.toTicketDTO(savedTicket);
  }

  @Transactional
  public TicketDTO checkOutVehicle(String ticketNumber) {
    Ticket ticket =
        ticketRepository
            .findByTicketNumber(ticketNumber)
            .orElseThrow(() -> new IllegalArgumentException("Ticket not found"));

    if (!ticket.isActive()) {
      throw new IllegalStateException("Ticket is not active");
    }

    PricingStrategy strategy = pricingStrategyFactory.getStrategy(ticket.getPricingType());
    double fee = strategy.calculateFee(ticket);
    ticket.setCalculatedFee(fee);

    ticket.completeCheckout(LocalDateTime.now());

    Ticket updatedTicket = ticketRepository.save(ticket);
    log.info(
        "Vehicle {} checked out, fee: ${}, ticket: {}",
        ticket.getVehicle().getLicensePlate(),
        fee,
        ticketNumber);

    return parkingMapper.toTicketDTO(updatedTicket);
  }

  @Transactional
  public TicketDTO checkOutVehicleByLicensePlate(String licensePlate) {
    Ticket activeTicket =
        ticketRepository
            .findByVehicleLicensePlateAndStatus(licensePlate, TicketStatus.ACTIVE)
            .orElseThrow(
                () ->
                    new IllegalArgumentException(
                        "No active ticket found for vehicle: " + licensePlate));

    return checkOutVehicle(activeTicket.getTicketNumber());
  }

  public List<TicketDTO> getActiveTickets() {
    return parkingMapper.toTicketDTOs(ticketRepository.findByStatus(TicketStatus.ACTIVE));
  }

  public List<TicketDTO> getActiveTicketsByParkingLot(Long parkingLotId) {
    List<Ticket> list =
        ticketRepository.findAll().stream()
            .filter(
                ticket ->
                    ticket.isActive()
                        && ticket
                            .getParkingSlot()
                            .getLevel()
                            .getParkingLot()
                            .getId()
                            .equals(parkingLotId))
            .toList();
    return parkingMapper.toTicketDTOs(list);
  }

  private SlotType determineSlotTypeForVehicle(VehicleType vehicleType) {
    return switch (vehicleType) {
      case CAR -> SlotType.COMPACT;
      case TRUCK -> SlotType.LARGE;
      case MOTORCYCLE -> SlotType.MOTORCYCLE;
    };
  }

  private String generateTicketNumber() {
    String ticketNumber;
    do {
      ticketNumber = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    } while (ticketRepository.existsByTicketNumber(ticketNumber));
    return ticketNumber;
  }
}
