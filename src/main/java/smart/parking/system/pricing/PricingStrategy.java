package smart.parking.system.pricing;

import smart.parking.system.domain.Ticket;

public interface PricingStrategy {

  double calculateFee(Ticket ticket);
}
