package smart.parking.system.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import smart.parking.system.domain.Level;

@Repository
public interface LevelRepository extends JpaRepository<Level, Long> {

  List<Level> findByParkingLotIdOrderByName(Long parkingLotId);

  boolean existsByParkingLotIdAndName(Long parkingLotId, String name);
}
