package campusparking.reservation;

/** State interface: each reservation state defines allowed operations. */
public interface ReservationState {
    void cancel(Reservation reservation);
    void complete(Reservation reservation);
    String getStatus();
}
