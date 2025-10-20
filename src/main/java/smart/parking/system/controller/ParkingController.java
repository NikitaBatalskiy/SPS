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
import smart.parking.system.domain.dto.TicketDTO;
import smart.parking.system.domain.enums.PricingType;
import smart.parking.system.domain.enums.VehicleType;
import smart.parking.system.service.ParkingService;

@RestController
@RequestMapping("/api/v1/parking")
@Tag(
    name = "Parking API",
    description =
        "API for vehicle parking operations - check-in, check-out, and session management")
@RequiredArgsConstructor
public class ParkingController {

  private final ParkingService parkingService;

  @PostMapping("/check-in")
  @Operation(
      summary = "Check-in a vehicle",
      description =
          "Checks in a vehicle to the parking system, assigns an available slot, and generates a parking ticket")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Vehicle checked in successfully",
        content = @Content(schema = @Schema(implementation = TicketDTO.class))),
    @ApiResponse(responseCode = "400", description = "Invalid input parameters"),
    @ApiResponse(responseCode = "404", description = "Parking lot not found"),
    @ApiResponse(responseCode = "409", description = "No available slots for the vehicle type")
  })
  public ResponseEntity<TicketDTO> checkInVehicle(
      @Parameter(description = "Vehicle license plate number", example = "ABC123", required = true)
          @RequestParam
          String licensePlate,
      @Parameter(description = "Type of the vehicle", example = "CAR", required = true)
          @RequestParam
          VehicleType vehicleType,
      @Parameter(description = "ID of the parking lot", example = "1", required = true)
          @RequestParam
          Long parkingLotId,
      @Parameter(description = "Pricing type for this parking session", example = "HOURLY")
          @RequestParam(required = false)
          PricingType pricingType) {
    return ResponseEntity.ok(
        parkingService.checkInVehicle(licensePlate, vehicleType, parkingLotId, pricingType));
  }

  @PostMapping("/check-out/ticket/{ticketNumber}")
  @Operation(
      summary = "Check-out by ticket number",
      description =
          "Checks out a vehicle using the ticket number, calculates parking fee, and frees the parking slot")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Vehicle checked out successfully",
        content = @Content(schema = @Schema(implementation = TicketDTO.class))),
    @ApiResponse(responseCode = "404", description = "Ticket not found"),
    @ApiResponse(responseCode = "400", description = "Ticket is not active or already completed")
  })
  public ResponseEntity<TicketDTO> checkOutVehicle(
      @Parameter(description = "Unique ticket number", example = "TKT-A1B2C3D4", required = true)
          @PathVariable
          String ticketNumber) {
    return ResponseEntity.ok(parkingService.checkOutVehicle(ticketNumber));
  }

  @PostMapping("/check-out/vehicle/{licensePlate}")
  @Operation(
      summary = "Check-out by license plate",
      description =
          "Checks out a vehicle using the license plate number (finds active ticket automatically)")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Vehicle checked out successfully",
        content = @Content(schema = @Schema(implementation = TicketDTO.class))),
    @ApiResponse(responseCode = "404", description = "No active ticket found for this vehicle")
  })
  public ResponseEntity<TicketDTO> checkOutVehicleByLicensePlate(
      @Parameter(description = "Vehicle license plate number", example = "ABC123", required = true)
          @PathVariable
          String licensePlate) {
    return ResponseEntity.ok(parkingService.checkOutVehicleByLicensePlate(licensePlate));
  }

  @GetMapping("/active-tickets")
  @Operation(
      summary = "Get active parking sessions",
      description = "Retrieves a list of all currently active parking sessions in the system")
  @ApiResponse(responseCode = "200", description = "List of active tickets retrieved successfully")
  public ResponseEntity<List<TicketDTO>> getActiveTickets() {
    return ResponseEntity.ok(parkingService.getActiveTickets());
  }

  @GetMapping("/active-tickets/parking-lot/{parkingLotId}")
  @Operation(
      summary = "Get active sessions by parking lot",
      description = "Retrieves active parking sessions for a specific parking lot")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Active tickets retrieved successfully"),
    @ApiResponse(responseCode = "404", description = "Parking lot not found")
  })
  public ResponseEntity<List<TicketDTO>> getActiveTicketsByParkingLot(
      @Parameter(description = "ID of the parking lot", example = "1", required = true)
          @PathVariable
          Long parkingLotId) {
    return ResponseEntity.ok(parkingService.getActiveTicketsByParkingLot(parkingLotId));
  }
}
