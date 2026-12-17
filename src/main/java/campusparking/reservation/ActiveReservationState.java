package campusparking.reservation;

/**
 * Represents an active reservation that can either
 * be cancelled or completed.
 */
public class ActiveReservationState implements ReservationState{


	@Override
	public void cancel(Reservation reservation) {
		reservation.setState(new CancelledReservationState());
	}

	@Override
	public void complete(Reservation reservation) {
	    reservation.setState(new CompletedReservationState());
	}

	@Override
	public String getStatus() {
        return  "ACTIVE";
	}


}