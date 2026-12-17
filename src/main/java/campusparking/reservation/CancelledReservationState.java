package campusparking.reservation;

/**
 * Represents a cancelled reservation.
 * Both cancellation and completion are rejected because
 * cancellation is a terminal state.
 */
public class CancelledReservationState implements ReservationState{

	@Override
	public void cancel(Reservation reservation) {
		throw new IllegalStateException("Reservation is already cancelled!");
	}

	@Override
	public void complete(Reservation reservation) {
	    throw new IllegalStateException("Can't Complete Reservation, Reservation is already cancelled!");
	}

	@Override
	public String getStatus() {
        return  "CANCELLED";
	}
}