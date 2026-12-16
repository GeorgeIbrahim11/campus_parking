package campusparking.reservation;

public class ActiveReservationState implements ReservationState {
    @Override
    public void cancel(Reservation reservation) {
        reservation.setState(new CancelledReservationState());
    }

    @Override
    public void complete(Reservation reservation) {
        reservation.setState(new CompletedReservationState());
    }

    @Override
    public String getStatus() { return "ACTIVE"; }
}
