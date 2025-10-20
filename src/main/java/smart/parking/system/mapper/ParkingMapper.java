package smart.parking.system.mapper;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import smart.parking.system.domain.*;
import smart.parking.system.domain.dto.*;

@Mapper(componentModel = "spring")
public interface ParkingMapper {

  ParkingLotDTO toParkingLotDTO(ParkingLot parkingLot);

  @Mapping(target = "parkingLotId", source = "parkingLot.id")
  @Mapping(target = "parkingLotName", source = "parkingLot.name")
  LevelDTO toLevelDTO(Level level);

  @Mapping(target = "parkingLot", ignore = true)
  Level toLevel(LevelDTO levelDTO);

  @Mapping(target = "levelId", source = "level.id")
  @Mapping(target = "levelName", source = "level.name")
  ParkingSlotDTO toParkingSlotDTO(ParkingSlot parkingSlot);

  @Mapping(target = "level", ignore = true)
  ParkingSlot toParkingSlot(ParkingSlotDTO parkingSlotDTO);

  VehicleDTO toVehicleDTO(Vehicle vehicle);

  Vehicle toVehicle(VehicleDTO vehicleDTO);

  @Mapping(target = "licensePlate", source = "vehicle.licensePlate")
  @Mapping(target = "vehicleType", source = "vehicle.vehicleType")
  @Mapping(target = "slotId", source = "parkingSlot.id")
  @Mapping(target = "slotNumber", source = "parkingSlot.slotNumber")
  @Mapping(target = "slotType", source = "parkingSlot.slotType")
  @Mapping(target = "levelId", source = "parkingSlot.level.id")
  @Mapping(
      target = "totalDuration",
      expression = "java(calculateDuration(ticket.getEntryTime(), ticket.getExitTime()))")
  TicketDTO toTicketDTO(Ticket ticket);

  default String calculateDuration(LocalDateTime entryTime, LocalDateTime exitTime) {
    if (exitTime == null) return "Active session";

    Duration duration = Duration.between(entryTime, exitTime);
    long hours = duration.toHours();
    long minutes = duration.toMinutesPart();

    if (hours == 0) {
      return minutes + " minutes";
    } else if (minutes == 0) {
      return hours + " hours";
    } else {
      return hours + " hours " + minutes + " minutes";
    }
  }

  List<ParkingLotDTO> toParkingLotDTOs(List<ParkingLot> parkingLots);

  List<LevelDTO> toLevelDTOs(List<Level> levels);

  List<ParkingSlotDTO> toParkingSlotDTOs(List<ParkingSlot> parkingSlots);

  List<TicketDTO> toTicketDTOs(List<Ticket> tickets);
}
