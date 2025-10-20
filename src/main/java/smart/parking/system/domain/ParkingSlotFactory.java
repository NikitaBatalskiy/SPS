package smart.parking.system.domain;

import org.springframework.stereotype.Component;
import smart.parking.system.domain.enums.SlotStatus;
import smart.parking.system.domain.enums.SlotType;

@Component
public class ParkingSlotFactory {

  public ParkingSlot createParkingSlot(String slotNumber, SlotType slotType, Level level) {
    return switch (slotType) {
      case COMPACT -> new ParkingSlot(slotNumber, SlotType.COMPACT, SlotStatus.AVAILABLE, level);
      case LARGE -> new ParkingSlot(slotNumber, SlotType.LARGE, SlotStatus.AVAILABLE, level);
      case MOTORCYCLE ->
          new ParkingSlot(slotNumber, SlotType.MOTORCYCLE, SlotStatus.AVAILABLE, level);
      case HANDICAPPED ->
          new ParkingSlot(slotNumber, SlotType.HANDICAPPED, SlotStatus.AVAILABLE, level);
    };
  }

  public ParkingSlot createCompactSlot(String slotNumber, Level level) {
    return new ParkingSlot(slotNumber, SlotType.COMPACT, SlotStatus.AVAILABLE, level);
  }

  public ParkingSlot createLargeSlot(String slotNumber, Level level) {
    return new ParkingSlot(slotNumber, SlotType.LARGE, SlotStatus.AVAILABLE, level);
  }

  public ParkingSlot createMotorcycleSlot(String slotNumber, Level level) {
    return new ParkingSlot(slotNumber, SlotType.MOTORCYCLE, SlotStatus.AVAILABLE, level);
  }

  public ParkingSlot createHandicappedSlot(String slotNumber, Level level) {
    return new ParkingSlot(slotNumber, SlotType.HANDICAPPED, SlotStatus.AVAILABLE, level);
  }
}
