package smart.parking.system.domain.dto;

import java.util.ArrayList;
import java.util.List;

public record ParkingLotDTO(Long id, String name, List<LevelDTO> levels) {
  public ParkingLotDTO {
    levels = levels != null ? levels : new ArrayList<>();
  }
}
