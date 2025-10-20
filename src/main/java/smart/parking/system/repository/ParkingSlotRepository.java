package smart.parking.system.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import smart.parking.system.domain.ParkingSlot;
import smart.parking.system.domain.enums.SlotType;

@Repository
public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {

  @Query(
      "SELECT ps FROM ParkingSlot ps WHERE ps.level.parkingLot.id = :parkingLotId "
          + "AND ps.slotType = :slotType AND ps.status = 'AVAILABLE' ORDER BY ps.slotNumber")
  List<ParkingSlot> findAvailableSlotsByParkingLotAndType(
      @Param("parkingLotId") Long parkingLotId, @Param("slotType") SlotType slotType);

  boolean existsByLevelIdAndSlotNumber(Long levelId, String slotNumber);
}
