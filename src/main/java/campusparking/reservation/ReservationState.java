package campusparking.reservation;

/**
 * Defines the operations whose behavior depends on
 * the current state of a reservation.
 */
public interface ReservationState {

    void cancel(Reservation reservation);

    void complete(Reservation reservation);

    String getStatus();

}