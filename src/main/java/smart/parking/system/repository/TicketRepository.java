package smart.parking.system.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import smart.parking.system.domain.Ticket;
import smart.parking.system.domain.enums.TicketStatus;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

  Optional<Ticket> findByTicketNumber(String ticketNumber);

  List<Ticket> findByStatus(TicketStatus status);

  Optional<Ticket> findByVehicleLicensePlateAndStatus(String licensePlate, TicketStatus status);

  @Query("SELECT t FROM Ticket t WHERE t.parkingSlot.id = :slotId AND t.status = 'ACTIVE'")
  Optional<Ticket> findActiveTicketBySlotId(@Param("slotId") Long slotId);

  boolean existsByTicketNumber(String ticketNumber);
}
