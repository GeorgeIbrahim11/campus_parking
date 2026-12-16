package campusparking.reservation;

import campusparking.driver.Driver;
import campusparking.driver.Vehicle;
import campusparking.observer.ParkingEvent;
import campusparking.observer.ParkingEventPublisher;
import campusparking.observer.ReservationEventType;
import campusparking.parking.ParkingComponent;
import campusparking.parking.ParkingSpace;
import campusparking.parking.ParkingSpaceIterator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Model/service that applies reservation rules and coordinates State and Observer. */
public class ReservationService {
    private final Map<String, Reservation> reservations = new LinkedHashMap<>();
    private final ParkingComponent parkingRoot;
    private final ParkingEventPublisher eventPublisher;
    private int nextReservationNumber = 1;

    public ReservationService(ParkingComponent parkingRoot, ParkingEventPublisher eventPublisher) {
        if (parkingRoot == null || eventPublisher == null)
            throw new IllegalArgumentException("Parking root and event publisher are required.");
        this.parkingRoot = parkingRoot;
        this.eventPublisher = eventPublisher;
    }

    public List<ParkingSpace> getAvailableSpaces(Driver driver, LocalDateTime start, LocalDateTime end) {
        validatePeriod(start, end);
        if (driver == null) throw new IllegalArgumentException("Driver is required.");
        List<ParkingSpace> result = new ArrayList<>();
        ParkingSpaceIterator iterator = parkingRoot.createIterator();
        while (iterator.hasNext()) {
            ParkingSpace space = iterator.next();
            if (space.isCompatibleWith(driver) && space.isAvailable(start, end)) result.add(space);
        }
        return Collections.unmodifiableList(result);
    }

    /** Lists all free spaces; category compatibility is checked again when reserving. */
    public List<ParkingSpace> getAvailableSpaces(LocalDateTime start, LocalDateTime end) {
        validatePeriod(start, end);
        List<ParkingSpace> result = new ArrayList<>();
        ParkingSpaceIterator iterator = parkingRoot.createIterator();
        while (iterator.hasNext()) {
            ParkingSpace space = iterator.next();
            if (space.isAvailable(start, end)) result.add(space);
        }
        return Collections.unmodifiableList(result);
    }

    public Reservation createReservation(Driver driver, Vehicle vehicle, ParkingSpace space,
                                         LocalDateTime start, LocalDateTime end) {
        validatePeriod(start, end);
        if (driver == null || vehicle == null || space == null)
            throw new IllegalArgumentException("Driver, vehicle, and parking space are required.");
        if (!driver.ownsVehicle(vehicle)) {
            throw new IllegalArgumentException("The selected vehicle does not belong to this driver.");
        }
        ParkingSpace registeredSpace = findSpaceById(space.getSpaceId());
        if (registeredSpace != space) {
            throw new IllegalArgumentException("The selected space is not part of this campus parking lot.");
        }
        if (!space.isCompatibleWith(driver)) {
            throw new IllegalStateException("Space " + space.getSpaceId() + " is not allowed for " + driver.getCategory() + " drivers.");
        }
        if (!space.isAvailable(start, end)) {
            throw new IllegalStateException("Space " + space.getSpaceId() + " already has an overlapping reservation.");
        }

        BigDecimal fee = driver.getFeeStrategy().calculateFee(start, end);
        String id = String.format("R%03d", nextReservationNumber++);
        Reservation reservation = new Reservation(id, start, end, fee, driver, vehicle, space);
        space.addReservation(reservation);
        reservations.put(id, reservation);

        // Notify observers only after the reservation has been successfully stored.
        eventPublisher.notifyObservers(new ParkingEvent(ReservationEventType.CREATED, reservation));
        return reservation;
    }

    public void cancelReservation(String reservationId) {
        Reservation reservation = findReservation(reservationId);
        reservation.cancel(); // State pattern validates and changes the state.
        reservation.getSpace().removeReservation(reservation); // Release the space.
        eventPublisher.notifyObservers(new ParkingEvent(ReservationEventType.CANCELLED, reservation));
    }

    public void completeReservation(String reservationId) {
        Reservation reservation = findReservation(reservationId);
        reservation.complete(); // State pattern validates and changes the state.
        reservation.getSpace().removeReservation(reservation); // Release the space.
        eventPublisher.notifyObservers(new ParkingEvent(ReservationEventType.COMPLETED, reservation));
    }

    public Reservation findReservation(String id) {
        Reservation reservation = reservations.get(id);
        if (reservation == null) throw new IllegalArgumentException("Reservation not found: " + id);
        return reservation;
    }

    public ParkingSpace findSpaceById(String spaceId) {
        ParkingSpaceIterator iterator = parkingRoot.createIterator();
        while (iterator.hasNext()) {
            ParkingSpace space = iterator.next();
            if (space.getSpaceId().equalsIgnoreCase(spaceId)) return space;
        }
        throw new IllegalArgumentException("Parking space not found: " + spaceId);
    }

    public List<Reservation> getAllReservations() {
        return Collections.unmodifiableList(new ArrayList<>(reservations.values()));
    }

    private static void validatePeriod(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be later than start time.");
        }
    }
}
