package campusparking.driver;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Strategy interface for interchangeable parking-fee policies. */
public interface FeeStrategy {
    BigDecimal calculateFee(LocalDateTime start, LocalDateTime end);
}
