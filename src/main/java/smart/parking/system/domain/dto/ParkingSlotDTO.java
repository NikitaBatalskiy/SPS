package smart.parking.system.domain.dto;

import smart.parking.system.domain.enums.SlotStatus;
import smart.parking.system.domain.enums.SlotType;

public record ParkingSlotDTO(
    Long id,
    String slotNumber,
    SlotType slotType,
    SlotStatus status,
    Long levelId,
    String levelName) {}
