package smart.parking.system.pricing;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import smart.parking.system.domain.enums.PricingType;

@Component
@RequiredArgsConstructor
public class PricingStrategyFactory {

  private final Map<String, PricingStrategy> strategies;

  public PricingStrategy getStrategy(PricingType type) {
    return switch (type) {
      case HOURLY -> getByName("hourlyPricingStrategy");
      case DAILY -> getByName("dailyPricingStrategy");
      case MONTHLY -> getByName("monthlyPricingStrategy");
    };
  }

  private PricingStrategy getByName(String name) {
    PricingStrategy strategy = strategies.get(name);
    if (strategy == null) {
      throw new IllegalArgumentException("Unknown pricing strategy: " + name);
    }
    return strategy;
  }
}
