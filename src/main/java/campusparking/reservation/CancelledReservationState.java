package campusparking.reservation;

public class CancelledReservationState implements ReservationState {
    @Override
    public void cancel(Reservation reservation) {
        throw new IllegalStateException("A cancelled reservation cannot be cancelled again.");
    }

    @Override
    public void complete(Reservation reservation) {
        throw new IllegalStateException("A cancelled reservation cannot be completed.");
    }

    @Override
    public String getStatus() { return "CANCELLED"; }
}
