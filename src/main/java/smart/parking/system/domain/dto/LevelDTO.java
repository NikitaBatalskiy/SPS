package smart.parking.system.domain.dto;

import java.util.ArrayList;
import java.util.List;

public record LevelDTO(
    Long id, String name, Long parkingLotId, String parkingLotName, List<ParkingSlotDTO> slots) {
  public LevelDTO {
    slots = slots != null ? slots : new ArrayList<>();
  }
}
