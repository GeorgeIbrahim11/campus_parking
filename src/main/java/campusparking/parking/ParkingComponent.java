package campusparking.parking;

import java.time.LocalDateTime;
import java.util.List;

/** Common interface for the lot, its zones, and the individual parking spaces. */
public interface ParkingComponent {
    /** Counts all physical spaces represented by this component, including booked spaces. */
    int getCapacity();

    /** Counts the spaces that are free for the entire requested period. */
    int getAvailableCount(LocalDateTime start, LocalDateTime end);

    /** Returns the direct children. An individual parking space has none. */
    List<ParkingComponent> getChildren();

    /** Visits the individual spaces starting from this lot, zone, or space. */
    ParkingSpaceIterator createIterator();
}
