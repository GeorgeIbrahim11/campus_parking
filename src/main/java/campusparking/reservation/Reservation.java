package campusparking.reservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

import campusparking.driver.Driver;
import campusparking.driver.Vehicle;
import campusparking.parking.ParkingSpace;

/**
 * Represents a parking reservation and acts as the Context
 * in the State design pattern.
 *
 * Stores reservation details and delegates lifecycle operations
 * to its current ReservationState.
 */
public class Reservation{

    private final String reservationId;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final BigDecimal fee;
    private final Driver driver;
    private final Vehicle vehicle;
    private final ParkingSpace space;

    private ReservationState state;

    public Reservation(String reservationId, LocalDateTime startTime, LocalDateTime endTime, BigDecimal fee,
        Driver driver, Vehicle vehicle, ParkingSpace space) {

        this.reservationId = Objects.requireNonNull(reservationId);
        this.startTime = Objects.requireNonNull(startTime);
        this.endTime = Objects.requireNonNull(endTime);
        this.fee = Objects.requireNonNull(fee);
        this.driver = Objects.requireNonNull(driver);
        this.vehicle = Objects.requireNonNull(vehicle);
        this.space = Objects.requireNonNull(space);

        // Reject empty reservation IDs
        if (reservationId.isBlank()){
            throw new IllegalArgumentException("Reservation ID Cannot Be Empty!");
        }

        // Check if endTime comes after startTime
        if (!endTime.isAfter(startTime)){
            throw new IllegalArgumentException("End time must be later than start time.");
        }

        // Reject negative fees
        if (fee.signum() < 0) {
            throw new IllegalArgumentException("Reservation fee cannot be negative.");
        }

        this.state = new ActiveReservationState();
    }

    // Updates the current state during a valid state transition.
    void setState(ReservationState state){
        this.state = Objects.requireNonNull(state, "State cannot be null");
    }

    public void cancel(){
        state.cancel(this);
    }

    public void complete(){
        state.complete(this);
    }

    public String getStatus() {
        return state.getStatus();
	}

    public String getReservationId(){
        return reservationId;
    }

    public LocalDateTime getStartTime(){
        return startTime;
    }

    public LocalDateTime getEndTime(){
        return endTime;
    }

    public BigDecimal getFee(){
        return fee;
    }

    public Driver getDriver(){
        return driver;
    }

    public Vehicle getVehicle(){
        return vehicle;
    }

    public ParkingSpace getSpace(){
        return space;
    }
}