package smart.parking.system.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import smart.parking.system.domain.Level;
import smart.parking.system.domain.ParkingLot;
import smart.parking.system.domain.ParkingSlot;
import smart.parking.system.domain.ParkingSlotFactory;
import smart.parking.system.domain.dto.LevelDTO;
import smart.parking.system.domain.dto.ParkingLotDTO;
import smart.parking.system.domain.dto.ParkingSlotDTO;
import smart.parking.system.domain.enums.SlotStatus;
import smart.parking.system.domain.enums.SlotType;
import smart.parking.system.mapper.ParkingMapper;
import smart.parking.system.repository.LevelRepository;
import smart.parking.system.repository.ParkingLotRepository;
import smart.parking.system.repository.ParkingSlotRepository;

@ExtendWith(MockitoExtension.class)
class ParkingLotServiceTest {

  @Mock private ParkingLotRepository parkingLotRepository;

  @Mock private LevelRepository levelRepository;

  @Mock private ParkingSlotRepository parkingSlotRepository;

  @Mock private ParkingSlotFactory parkingSlotFactory;

  @Mock private ParkingMapper parkingMapper;

  @InjectMocks private ParkingLotService parkingLotService;

  @Test
  void shouldCreateParkingLotSuccessfully() {
    String parkingLotName = "Test Parking";
    ParkingLot parkingLot = new ParkingLot();
    parkingLot.setId(1L);
    parkingLot.setName(parkingLotName);

    ParkingLotDTO parkingLotDTO = new ParkingLotDTO(1L, parkingLotName, List.of());

    when(parkingLotRepository.existsByName(parkingLotName)).thenReturn(false);
    when(parkingLotRepository.save(any(ParkingLot.class))).thenReturn(parkingLot);
    when(parkingMapper.toParkingLotDTO(parkingLot)).thenReturn(parkingLotDTO);

    ParkingLotDTO result = parkingLotService.createParkingLot(parkingLotName);

    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(1L);
    assertThat(result.name()).isEqualTo(parkingLotName);
    verify(parkingLotRepository).save(any(ParkingLot.class));
    verify(parkingMapper).toParkingLotDTO(parkingLot);
  }

  @Test
  void shouldThrowExceptionWhenCreatingParkingLotWithExistingName() {
    String existingName = "Existing Parking";
    when(parkingLotRepository.existsByName(existingName)).thenReturn(true);

    assertThatThrownBy(() -> parkingLotService.createParkingLot(existingName))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Parking lot with name '" + existingName + "' already exists");
  }

  @Test
  void shouldAddLevelToParkingLot() {
    Long parkingLotId = 1L;
    String levelName = "Ground Floor";

    ParkingLot parkingLot = new ParkingLot();
    parkingLot.setId(parkingLotId);
    parkingLot.setName("Test Parking");

    Level level = new Level();
    level.setId(1L);
    level.setName(levelName);
    level.setParkingLot(parkingLot);

    LevelDTO levelDTO = new LevelDTO(1L, levelName, parkingLotId, "Test Parking", List.of());

    when(parkingLotRepository.findById(parkingLotId)).thenReturn(Optional.of(parkingLot));
    when(levelRepository.existsByParkingLotIdAndName(parkingLotId, levelName)).thenReturn(false);
    when(levelRepository.save(any(Level.class))).thenReturn(level);
    when(parkingMapper.toLevelDTO(level)).thenReturn(levelDTO);

    LevelDTO result = parkingLotService.addLevelToParkingLot(parkingLotId, levelName);

    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(1L);
    assertThat(result.name()).isEqualTo(levelName);
    verify(levelRepository).save(any(Level.class));
    verify(parkingMapper).toLevelDTO(level);
  }

  @Test
  void shouldAddParkingSlotToLevel() {
    Long levelId = 1L;
    String slotNumber = "A-001";
    SlotType slotType = SlotType.COMPACT;

    Level level = new Level();
    level.setId(levelId);
    level.setName("Ground Floor");

    ParkingSlot parkingSlot = new ParkingSlot();
    parkingSlot.setId(1L);
    parkingSlot.setSlotNumber(slotNumber);
    parkingSlot.setSlotType(slotType);
    parkingSlot.setLevel(level);

    ParkingSlotDTO parkingSlotDTO =
        new ParkingSlotDTO(1L, slotNumber, slotType, SlotStatus.AVAILABLE, levelId, "Ground Floor");

    when(levelRepository.findById(levelId)).thenReturn(Optional.of(level));
    when(parkingSlotRepository.existsByLevelIdAndSlotNumber(levelId, slotNumber)).thenReturn(false);
    when(parkingSlotFactory.createParkingSlot(slotNumber, slotType, level)).thenReturn(parkingSlot);
    when(parkingSlotRepository.save(parkingSlot)).thenReturn(parkingSlot);
    when(parkingMapper.toParkingSlotDTO(parkingSlot)).thenReturn(parkingSlotDTO);

    ParkingSlotDTO result = parkingLotService.addParkingSlotToLevel(levelId, slotNumber, slotType);

    assertThat(result).isNotNull();
    assertThat(result.id()).isEqualTo(1L);
    assertThat(result.slotNumber()).isEqualTo(slotNumber);
    assertThat(result.slotType()).isEqualTo(slotType);
    verify(parkingSlotRepository).save(parkingSlot);
    verify(parkingMapper).toParkingSlotDTO(parkingSlot);
  }
}
