package smart.parking.system.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import smart.parking.system.domain.enums.SlotStatus;
import smart.parking.system.domain.enums.SlotType;

@Entity
@Table(
    name = "parking_slots",
    uniqueConstraints = @UniqueConstraint(columnNames = {"level_id", "slot_number"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ParkingSlot {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "slot_number", nullable = false)
  private String slotNumber;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private SlotType slotType;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private SlotStatus status = SlotStatus.AVAILABLE;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "level_id", nullable = false)
  private Level level;

  public ParkingSlot(String slotNumber, SlotType slotType, SlotStatus status, Level level) {
    this.slotNumber = slotNumber;
    this.slotType = slotType;
    this.status = status;
    this.level = level;
  }
}
