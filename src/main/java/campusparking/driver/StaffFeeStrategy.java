package campusparking.driver;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

public class StaffFeeStrategy implements FeeStrategy {
    private final BigDecimal hourlyRate;

    public StaffFeeStrategy(BigDecimal hourlyRate) {
        this.hourlyRate = Objects.requireNonNull(hourlyRate, "Hourly rate is required.");
        if (hourlyRate.signum() < 0) throw new IllegalArgumentException("Hourly rate cannot be negative.");
    }

    @Override
    public BigDecimal calculateFee(LocalDateTime start, LocalDateTime end) {
        long hours = billedHours(start, end);
        return hourlyRate.multiply(BigDecimal.valueOf(hours)).setScale(2, RoundingMode.HALF_UP);
    }

    private long billedHours(LocalDateTime start, LocalDateTime end) {
        long minutes = Duration.between(start, end).toMinutes();
        if (minutes <= 0) throw new IllegalArgumentException("End time must be after start time.");
        return Math.max(1, (minutes + 59) / 60);
    }
}
