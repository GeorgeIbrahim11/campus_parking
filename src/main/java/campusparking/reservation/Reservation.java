package campusparking.reservation;

import campusparking.driver.Driver;
import campusparking.driver.Vehicle;
import campusparking.parking.ParkingSpace;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/** Reservation context for the State pattern. */
public class Reservation {
    private final String reservationId;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final BigDecimal fee;
    private final Driver driver;
    private final Vehicle vehicle;
    private final ParkingSpace space;
    private ReservationState state;

    public Reservation(String reservationId, LocalDateTime startTime, LocalDateTime endTime,
                       BigDecimal fee, Driver driver, Vehicle vehicle, ParkingSpace space) {
        this.reservationId = Objects.requireNonNull(reservationId);
        this.startTime = Objects.requireNonNull(startTime);
        this.endTime = Objects.requireNonNull(endTime);
        this.fee = Objects.requireNonNull(fee);
        this.driver = Objects.requireNonNull(driver);
        this.vehicle = Objects.requireNonNull(vehicle);
        this.space = Objects.requireNonNull(space);
        if (!endTime.isAfter(startTime)) throw new IllegalArgumentException("End time must be later than start time.");
        this.state = new ActiveReservationState();
    }

    public void cancel() { state.cancel(this); }
    public void complete() { state.complete(this); }
    public void setState(ReservationState state) { this.state = Objects.requireNonNull(state); }
    public String getStatus() { return state.getStatus(); }

    public String getReservationId() { return reservationId; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public BigDecimal getFee() { return fee; }
    public Driver getDriver() { return driver; }
    public Vehicle getVehicle() { return vehicle; }
    public ParkingSpace getSpace() { return space; }
    public ReservationState getState() { return state; }
}
