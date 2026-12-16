package campusparking.parking;

import campusparking.driver.Driver;
import campusparking.driver.DriverCategory;
import campusparking.reservation.Reservation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One physical parking space and its reservations. It is a leaf in the Composite. */
public class ParkingSpace implements ParkingComponent {
    private final String spaceId;
    private final SpaceCategory category;
    private final List<Reservation> reservations = new ArrayList<>();

    public ParkingSpace(String spaceId, SpaceCategory category) {
        if (spaceId == null || spaceId.isBlank()) {
            throw new IllegalArgumentException("Space ID is required.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Space category is required.");
        }

        this.spaceId = spaceId;
        this.category = category;
    }

    /** A single overlapping active reservation makes the space unavailable for the request. */
    public boolean isAvailable(LocalDateTime start, LocalDateTime end) {
        validatePeriod(start, end);
        for (Reservation reservation : reservations) {
            // Only active reservations can block the requested time.
            if (!"ACTIVE".equals(reservation.getStatus())) {
                continue;
            }
            if (overlaps(start, end, reservation.getStartTime(), reservation.getEndTime())) {
                return false;
            }
        }
        return true;
    }

    /** Checks driver eligibility. Time conflicts are checked by isAvailable. */
    public boolean isCompatibleWith(Driver driver) {
        switch (category) {
            case STANDARD:
                return true;
            case STAFF_ONLY:
                return driver.getCategory() == DriverCategory.STAFF;
            case VISITOR_ONLY:
                return driver.getCategory() == DriverCategory.VISITOR;
            default:
                throw new IllegalStateException("Unknown space category: " + category);
        }
    }

    public void addReservation(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation is required.");
        }
        // Check the time again before storing the reservation to prevent double-booking.
        if (!isAvailable(reservation.getStartTime(), reservation.getEndTime())) {
            throw new IllegalStateException("Space " + spaceId + " already has an overlapping reservation.");
        }
        reservations.add(reservation);
    }

    /** The reservation service calls this after a cancellation or completion. */
    public void removeReservation(Reservation reservation) {
        if (!reservations.remove(reservation)) {
            throw new IllegalStateException("Reservation was not active in space " + spaceId + ".");
        }
    }

    @Override
    public int getCapacity() {
        return 1;
    }

    @Override
    public int getAvailableCount(LocalDateTime start, LocalDateTime end) {
        if (isAvailable(start, end)) {
            return 1;
        }
        return 0;
    }

    @Override
    public List<ParkingComponent> getChildren() {
        return Collections.emptyList();
    }

    @Override
    public ParkingSpaceIterator createIterator() {
        return new ParkingSpaceIterator(this);
    }

    public String getSpaceId() {
        return spaceId;
    }

    public SpaceCategory getCategory() {
        return category;
    }

    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    private static boolean overlaps(LocalDateTime requestedStart, LocalDateTime requestedEnd,
                                    LocalDateTime reservedStart, LocalDateTime reservedEnd) {
        // The same space can be booked again as soon as a reservation ends.
        // Both comparisons must be strict so that two bookings can share an endpoint.
        return requestedStart.isBefore(reservedEnd) && reservedStart.isBefore(requestedEnd);
    }

    private static void validatePeriod(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be later than start time.");
        }
    }
}
