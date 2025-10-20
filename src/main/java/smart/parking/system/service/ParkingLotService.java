package smart.parking.system.service;

import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import smart.parking.system.domain.*;
import smart.parking.system.domain.dto.LevelDTO;
import smart.parking.system.domain.dto.ParkingLotDTO;
import smart.parking.system.domain.dto.ParkingSlotDTO;
import smart.parking.system.domain.enums.SlotStatus;
import smart.parking.system.domain.enums.SlotType;
import smart.parking.system.mapper.ParkingMapper;
import smart.parking.system.repository.LevelRepository;
import smart.parking.system.repository.ParkingLotRepository;
import smart.parking.system.repository.ParkingSlotRepository;
import smart.parking.system.repository.TicketRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ParkingLotService {

  private final ParkingLotRepository parkingLotRepository;
  private final LevelRepository levelRepository;
  private final ParkingSlotRepository parkingSlotRepository;
  private final TicketRepository ticketRepository;
  private final ParkingMapper parkingMapper;
  private final ParkingSlotFactory parkingSlotFactory;

  @Transactional
  public ParkingLotDTO createParkingLot(String name) {
    if (parkingLotRepository.existsByName(name)) {
      throw new IllegalArgumentException("Parking lot with name '" + name + "' already exists");
    }

    ParkingLot parkingLot = new ParkingLot();
    parkingLot.setName(name);

    ParkingLotDTO parkingLotDTO =
        parkingMapper.toParkingLotDTO(parkingLotRepository.save(parkingLot));
    log.info("Created parking lot: {}", name);
    return parkingLotDTO;
  }

  @Transactional
  public void deleteParkingLot(Long parkingLotId) {
    ParkingLot parkingLot =
        parkingLotRepository
            .findById(parkingLotId)
            .orElseThrow(() -> new IllegalArgumentException("Parking lot not found"));
    parkingLotRepository.delete(parkingLot);
    log.info("Deleted parking lot: {}", parkingLotId);
  }

  @Transactional
  public LevelDTO addLevelToParkingLot(Long parkingLotId, String levelName) {
    ParkingLot parkingLot =
        parkingLotRepository
            .findById(parkingLotId)
            .orElseThrow(() -> new IllegalArgumentException("Parking lot not found"));

    if (levelRepository.existsByParkingLotIdAndName(parkingLotId, levelName)) {
      throw new IllegalArgumentException("Level with name " + levelName + " already exists");
    }

    Level level = new Level();
    level.setName(levelName);
    parkingLot.addLevel(level);

    LevelDTO levelDto = parkingMapper.toLevelDTO(levelRepository.save(level));
    log.info("Added level '{}' to parking lot: {}", levelName, parkingLotId);
    return levelDto;
  }

  @Transactional
  public void removeLevelFromParkingLot(Long levelId) {
    Level level =
        levelRepository
            .findById(levelId)
            .orElseThrow(() -> new IllegalArgumentException("Level not found"));
    levelRepository.delete(level);
    log.info("Removed level: {}", levelId);
  }

  @Transactional
  public ParkingSlotDTO addParkingSlotToLevel(Long levelId, String slotNumber, SlotType slotType) {
    Level level =
        levelRepository
            .findById(levelId)
            .orElseThrow(() -> new IllegalArgumentException("Level not found"));

    if (parkingSlotRepository.existsByLevelIdAndSlotNumber(levelId, slotNumber)) {
      throw new IllegalArgumentException(
          "Slot with number '" + slotNumber + "' already exists in this level");
    }

    ParkingSlot slot = parkingSlotFactory.createParkingSlot(slotNumber, slotType, level);

    ParkingSlotDTO parkingSlotDTO =
        parkingMapper.toParkingSlotDTO(parkingSlotRepository.save(slot));
    log.info("Added parking slot '{}' of type {} to level: {}", slotNumber, slotType, levelId);
    return parkingSlotDTO;
  }

  @Transactional
  public void removeParkingSlotFromLevel(Long slotId) {
    ParkingSlot slot =
        parkingSlotRepository
            .findById(slotId)
            .orElseThrow(() -> new IllegalArgumentException("Parking slot not found"));

    Optional<Ticket> activeTicket = ticketRepository.findActiveTicketBySlotId(slotId);
    if (activeTicket.isPresent()) {
      throw new IllegalStateException("Cannot remove parking slot with active ticket");
    }

    parkingSlotRepository.delete(slot);
    log.info("Removed parking slot: {} from level: {}", slotId, slot.getLevel().getId());
  }

  @Transactional
  public void updateSlotStatus(Long slotId, SlotStatus status) {
    ParkingSlot slot =
        parkingSlotRepository
            .findById(slotId)
            .orElseThrow(() -> new IllegalArgumentException("Parking slot not found"));
    slot.setStatus(status);
    parkingSlotRepository.save(slot);
    log.info("Updated slot {} status to: {}", slotId, status);
  }

  public List<ParkingLotDTO> getAllParkingLots() {
    return parkingMapper.toParkingLotDTOs(parkingLotRepository.findAll());
  }

  public List<LevelDTO> getLevelsByParkingLot(Long parkingLotId) {
    return parkingMapper.toLevelDTOs(levelRepository.findByParkingLotIdOrderByName(parkingLotId));
  }
}
