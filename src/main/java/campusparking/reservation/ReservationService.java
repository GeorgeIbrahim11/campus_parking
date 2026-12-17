package campusparking.reservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import campusparking.driver.Driver;
import campusparking.driver.Vehicle;
import campusparking.observer.ParkingEvent;
import campusparking.observer.ParkingEventPublisher;
import campusparking.observer.ReservationEventType;
import campusparking.parking.ParkingComponent;
import campusparking.parking.ParkingSpace;
import campusparking.parking.ParkingSpaceIterator;

/**
 * Manages the reservation lifecycle, including availability
 * checking, reservation creation, cancellation and completion.
 *
 * Integrates the Composite, Iterator, Strategy, State and Observer
 * patterns to coordinate parking operations.
 */
public class ReservationService{

    private final Map<String, Reservation> reservations = new LinkedHashMap<>();
    private final ParkingComponent parkingRoot;
    private final ParkingEventPublisher eventPublisher;

    private int nextReservationNumber = 1;

    public ReservationService(ParkingComponent parkingRoot, ParkingEventPublisher eventPublisher){

        if (parkingRoot == null || eventPublisher == null){
            throw new IllegalArgumentException("Parking root and event publisher are required.");
        }

        this.parkingRoot = parkingRoot;
        this.eventPublisher = eventPublisher;
    }

    // Retrieves all spaces available during a specified period.
    public List<ParkingSpace> getAvailableSpaces(LocalDateTime start, LocalDateTime end){

        validatePeriod(start, end);

        List<ParkingSpace> result = new ArrayList<>();

        ParkingSpaceIterator iterator = parkingRoot.createIterator();

        while (iterator.hasNext()) {

            ParkingSpace space = iterator.next();

            if (space.isAvailable(start, end)) {
                result.add(space);
            }
        }

        return Collections.unmodifiableList(result);

    }


    // Validates that the requested period has a valid start and end.
    private static void validatePeriod(LocalDateTime start, LocalDateTime end){
        if(start == null || end == null){
            throw new IllegalArgumentException("Start and End periods must have a value");
        }

        if(!end.isAfter(start)){
            throw new IllegalArgumentException("End time must be after the start time");
        }
    }

    // Retrieves available spaces compatible with a particular driver.
    public List<ParkingSpace> getAvailableSpaces(Driver driver, LocalDateTime start, LocalDateTime end){

        if (driver == null){
            throw new IllegalArgumentException("Driver Should Be Specified");
        }

        List<ParkingSpace> availableDriverSpaces = new ArrayList<>();

        List<ParkingSpace> availableSpaces = getAvailableSpaces(start, end);

        for (ParkingSpace space: availableSpaces){
            if (space.isCompatibleWith(driver)){
                availableDriverSpaces.add(space);
            }
        }

        return Collections.unmodifiableList(availableDriverSpaces);
    }

    // Validates and creates a reservation, calculates its fee, and publishes a creation event.
    public Reservation createReservation(Driver driver, Vehicle vehicle, ParkingSpace parkingSpace,
        LocalDateTime start, LocalDateTime end){

        validatePeriod(start, end);

        if (driver == null || vehicle == null || parkingSpace == null) {
            throw new IllegalArgumentException("Driver, vehicle, and parking space are required.");
        }

        if (!driver.ownsVehicle(vehicle)) {
            throw new IllegalArgumentException("Driver doesn't own this vehicle");
        }

        ParkingSpace registeredSpace = findSpaceById(parkingSpace.getSpaceId());

        if (registeredSpace != parkingSpace) {
            throw new IllegalArgumentException(
                    "The selected space is not part of this campus parking lot.");
        }

        // Check space compatibility
        if (!registeredSpace.isCompatibleWith(driver)){
            throw new IllegalArgumentException("This parking space is not compatible with the driver.");
        }

        // Revalidate availability
        if (!registeredSpace.isAvailable(start, end)){
            throw new IllegalArgumentException("This parking space is no longer available for the requested period.");
        }

        BigDecimal fee = driver.getFeeStrategy().calculateFee(start, end);

        // Generate a unique reservation ID
        String reservationId = String.format("R%03d", nextReservationNumber);

        Reservation reservation = new Reservation(reservationId, start, end, fee, driver, vehicle, registeredSpace);

        registeredSpace.addReservation(reservation);

        reservations.put(reservationId, reservation);

        nextReservationNumber ++ ;

        ParkingEvent event = new ParkingEvent(ReservationEventType.CREATED, reservation);
        eventPublisher.notifyObservers(event);

        return reservation;
    }

    // Searches the parking hierarchy using the parking-space iterator.
    public ParkingSpace findSpaceById(String spaceId) {

        if (spaceId == null || spaceId.isBlank()) {
            throw new IllegalArgumentException("Space ID is required.");
        }

        ParkingSpaceIterator iterator = parkingRoot.createIterator();

        while (iterator.hasNext()) {

            ParkingSpace space = iterator.next();

            if (space.getSpaceId().equalsIgnoreCase(spaceId)) {
                return space;
            }
        }

        throw new IllegalArgumentException(
                "Parking space not found: " + spaceId);
    }

    // Cancels an active reservation, releases its space and publishes an event.
    public void cancelReservation(String reservationId){

        Reservation reservation = findReservation(reservationId);

        reservation.cancel();

        ParkingSpace reservedSpace = reservation.getSpace();
        reservedSpace.removeReservation(reservation);

        ParkingEvent event = new ParkingEvent(ReservationEventType.CANCELLED, reservation);
        eventPublisher.notifyObservers(event);
    }

    // Completes an active reservation, releases its space and publishes an event.
    public void completeReservation(String reservationId){

        Reservation reservation = findReservation(reservationId);

        reservation.complete();

        ParkingSpace reservedSpace = reservation.getSpace();
        reservedSpace.removeReservation(reservation);

        ParkingEvent event = new ParkingEvent(ReservationEventType.COMPLETED, reservation);
        eventPublisher.notifyObservers(event);
    }

    // Retrieves a reservation by ID or reports that it does not exist.
    public Reservation findReservation(String reservationId){

        if (reservationId == null || reservationId.isBlank()){
            throw new IllegalArgumentException("Reservation ID is required.");
        }

        Reservation reservation = reservations.get(reservationId);

        if (reservation == null){
            throw new IllegalArgumentException("Reservation with ID: "+ reservationId + " not found");
        }

        return reservation;
    }

    // Retrieves a reservation by ID or reports that it does not exist.
    public List<Reservation> getAllReservations(){

        return Collections.unmodifiableList(
            new ArrayList<>(reservations.values())); // Ensures that reservations can't be modified

    }

}