package campusparking.observer;

import campusparking.reservation.Reservation;
import java.time.LocalDateTime;
import java.util.Objects;
public class ParkingEvent {
    private final ReservationEventType type;
    private final Reservation reservation;
    private final LocalDateTime occurredAt;
    public ParkingEvent(ReservationEventType type, Reservation reservation) {

        this.type = Objects.requireNonNull(type);

        this.reservation = Objects.requireNonNull(reservation);

        this.occurredAt = LocalDateTime.now();
    }
    public ReservationEventType getType() {
        return type;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }
}
