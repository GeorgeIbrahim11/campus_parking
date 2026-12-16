package campusparking.reservation;

public class CompletedReservationState implements ReservationState {
    @Override
    public void cancel(Reservation reservation) {
        throw new IllegalStateException("A completed reservation cannot be cancelled.");
    }

    @Override
    public void complete(Reservation reservation) {
        throw new IllegalStateException("A completed reservation cannot be completed again.");
    }

    @Override
    public String getStatus() { return "COMPLETED"; }
}
