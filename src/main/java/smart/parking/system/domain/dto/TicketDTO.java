package smart.parking.system.domain.dto;

import java.time.LocalDateTime;
import smart.parking.system.domain.enums.PricingType;
import smart.parking.system.domain.enums.SlotType;
import smart.parking.system.domain.enums.VehicleType;

public record TicketDTO(
    Long id,
    String ticketNumber,
    String licensePlate,
    VehicleType vehicleType,
    Long slotId,
    String slotNumber,
    SlotType slotType,
    Long levelId,
    LocalDateTime entryTime,
    LocalDateTime exitTime,
    String totalDuration,
    PricingType pricingType,
    Double calculatedFee) {}
