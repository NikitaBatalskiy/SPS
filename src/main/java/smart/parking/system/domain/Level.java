package smart.parking.system.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "levels")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Level {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "parking_lot_id", nullable = false)
  private ParkingLot parkingLot;

  @OneToMany(mappedBy = "level", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("slotNumber")
  private List<ParkingSlot> slots = new ArrayList<>();
}
