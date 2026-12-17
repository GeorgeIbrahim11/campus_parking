package campusparking.reservation;

/**
 * Represents a completed reservation.
 * Further cancellation or completion operations are rejected.
 */
public class CompletedReservationState implements ReservationState{

	@Override
	public void cancel(Reservation reservation) {
		throw new IllegalStateException("Can't cancel reservation, Reservation is already completed!");
	}

	@Override
	public void complete(Reservation reservation) {
	    throw new IllegalStateException("Reservation Is Already Completed!");
	}

	@Override
	public String getStatus() {
        return  "COMPLETED";
	}


}