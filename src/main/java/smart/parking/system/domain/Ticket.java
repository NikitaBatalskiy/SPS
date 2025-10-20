package smart.parking.system.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import smart.parking.system.domain.enums.PricingType;
import smart.parking.system.domain.enums.SlotStatus;
import smart.parking.system.domain.enums.TicketStatus;

@Entity
@Table(name = "tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Ticket {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String ticketNumber;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "vehicle_license_plate", nullable = false)
  private Vehicle vehicle;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "parking_slot_id", nullable = false)
  private ParkingSlot parkingSlot;

  @Column(nullable = false)
  private LocalDateTime entryTime;

  private LocalDateTime exitTime;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private TicketStatus status = TicketStatus.ACTIVE;

  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  private PricingType pricingType;

  private Double calculatedFee;

  public boolean isActive() {
    return status == TicketStatus.ACTIVE;
  }

  public void completeCheckout(LocalDateTime checkoutTime) {
    this.exitTime = checkoutTime;
    this.status = TicketStatus.COMPLETED;
    this.parkingSlot.setStatus(SlotStatus.AVAILABLE);
  }
}
