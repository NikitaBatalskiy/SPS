package smart.parking.system.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import smart.parking.system.domain.dto.LevelDTO;
import smart.parking.system.domain.dto.ParkingLotDTO;
import smart.parking.system.domain.dto.ParkingSlotDTO;
import smart.parking.system.domain.enums.SlotStatus;
import smart.parking.system.domain.enums.SlotType;
import smart.parking.system.service.ParkingLotService;

@RestController
@RequestMapping("/api/v1/admin/parking-lots")
@Tag(name = "Admin API", description = "API for parking lot management operations")
@RequiredArgsConstructor
public class AdminController {

  private final ParkingLotService parkingLotService;

  @PostMapping
  @Operation(
      summary = "Create a new parking lot",
      description = "Creates a new parking lot with the specified name and unique code")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Parking lot created successfully",
        content = @Content(schema = @Schema(implementation = ParkingLotDTO.class))),
    @ApiResponse(responseCode = "400", description = "Invalid input or parking lot already exists")
  })
  public ResponseEntity<ParkingLotDTO> createParkingLot(
      @Parameter(
              description = "Name of the parking lot",
              example = "Downtown Parking",
              required = true)
          @RequestParam
          String name) {
    return ResponseEntity.ok(parkingLotService.createParkingLot(name));
  }

  @DeleteMapping("/{parkingLotId}")
  @Operation(
      summary = "Delete a parking lot",
      description = "Permanently deletes a parking lot and all its associated levels and slots")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Parking lot deleted successfully"),
    @ApiResponse(responseCode = "404", description = "Parking lot not found")
  })
  public ResponseEntity<Void> deleteParkingLot(
      @Parameter(description = "ID of the parking lot to delete", example = "1", required = true)
          @PathVariable
          Long parkingLotId) {
    parkingLotService.deleteParkingLot(parkingLotId);
    return ResponseEntity.ok().build();
  }

  @PostMapping("/{parkingLotId}/levels")
  @Operation(
      summary = "Add a level to parking lot",
      description = "Adds a new level (floor) to an existing parking lot")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Level added successfully",
        content = @Content(schema = @Schema(implementation = LevelDTO.class))),
    @ApiResponse(responseCode = "404", description = "Parking lot not found"),
    @ApiResponse(responseCode = "400", description = "Level with this floor number already exists")
  })
  public ResponseEntity<LevelDTO> addLevel(
      @Parameter(description = "ID of the parking lot", example = "1", required = true)
          @PathVariable
          Long parkingLotId,
      @Parameter(description = "Name of the level", example = "Ground Floor", required = true)
          @RequestParam
          String levelName) {
    return ResponseEntity.ok(parkingLotService.addLevelToParkingLot(parkingLotId, levelName));
  }

  @DeleteMapping("/levels/{levelId}")
  @Operation(
      summary = "Remove a level",
      description =
          "Removes a level from a parking lot. All parking slots in this level will also be removed.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Level removed successfully"),
    @ApiResponse(responseCode = "404", description = "Level not found")
  })
  public ResponseEntity<Void> removeLevel(
      @Parameter(description = "ID of the level to remove", example = "1", required = true)
          @PathVariable
          Long levelId) {
    parkingLotService.removeLevelFromParkingLot(levelId);
    return ResponseEntity.ok().build();
  }

  @PostMapping("/levels/{levelId}/slots")
  @Operation(
      summary = "Add a parking slot to level",
      description =
          "Adds a new parking slot to an existing level with specified type and unique number")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Parking slot added successfully",
        content = @Content(schema = @Schema(implementation = ParkingSlotDTO.class))),
    @ApiResponse(responseCode = "404", description = "Level not found"),
    @ApiResponse(
        responseCode = "400",
        description = "Slot with this number already exists in the level")
  })
  public ResponseEntity<ParkingSlotDTO> addParkingSlot(
      @Parameter(description = "ID of the level", example = "1", required = true) @PathVariable
          Long levelId,
      @Parameter(
              description = "Unique slot number within the level",
              example = "A-001",
              required = true)
          @RequestParam
          String slotNumber,
      @Parameter(description = "Type of the parking slot", example = "COMPACT", required = true)
          @RequestParam
          SlotType slotType) {
    return ResponseEntity.ok(
        parkingLotService.addParkingSlotToLevel(levelId, slotNumber, slotType));
  }

  @PutMapping("/slots/{slotId}/status")
  @Operation(
      summary = "Update parking slot status",
      description = "Updates the status of a parking slot (e.g., for maintenance purposes)")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Slot status updated successfully"),
    @ApiResponse(responseCode = "404", description = "Parking slot not found")
  })
  public ResponseEntity<Void> updateSlotStatus(
      @Parameter(description = "ID of the parking slot", example = "1", required = true)
          @PathVariable
          Long slotId,
      @Parameter(description = "New status for the slot", example = "AVAILABLE", required = true)
          @RequestParam
          SlotStatus status) {
    parkingLotService.updateSlotStatus(slotId, status);
    return ResponseEntity.ok().build();
  }

  @GetMapping
  @Operation(
      summary = "Get all parking lots",
      description = "Retrieves a list of all parking lots in the system")
  @ApiResponse(responseCode = "200", description = "List of parking lots retrieved successfully")
  public ResponseEntity<List<ParkingLotDTO>> getAllParkingLots() {
    return ResponseEntity.ok(parkingLotService.getAllParkingLots());
  }

  @GetMapping("/{parkingLotId}/levels")
  @Operation(
      summary = "Get parking lot levels",
      description = "Retrieves all levels of a specific parking lot")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Levels retrieved successfully"),
    @ApiResponse(responseCode = "404", description = "Parking lot not found")
  })
  public ResponseEntity<List<LevelDTO>> getLevels(
      @Parameter(description = "ID of the parking lot", example = "1", required = true)
          @PathVariable
          Long parkingLotId) {
    return ResponseEntity.ok(parkingLotService.getLevelsByParkingLot(parkingLotId));
  }

  @DeleteMapping("/slots/{slotId}")
  @Operation(
      summary = "Remove a parking slot",
      description =
          "Removes a parking slot from a level. Slot must be available and not have active tickets.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Parking slot removed successfully"),
    @ApiResponse(responseCode = "404", description = "Parking slot not found"),
    @ApiResponse(responseCode = "400", description = "Slot is occupied or has active tickets")
  })
  public ResponseEntity<Void> removeParkingSlot(
      @Parameter(description = "ID of the parking slot to remove", example = "1", required = true)
          @PathVariable
          Long slotId) {
    parkingLotService.removeParkingSlotFromLevel(slotId);
    return ResponseEntity.ok().build();
  }
}
