package campusparking.parking;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A lot groups parking zones in the Composite pattern. */
public class ParkingLot implements ParkingComponent {
    private final String lotId;
    private final String name;
    private final List<ParkingComponent> children = new ArrayList<>();

    public ParkingLot(String lotId, String name) {
        if (lotId == null || lotId.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Parking lot ID and name are required.");
        }

        this.lotId = lotId;
        this.name = name;
    }

    // The interface is shared, but the lot can only accept zones as direct children.
    public void add(ParkingComponent component) {
        if (!(component instanceof ParkingZone)) {
            throw new IllegalArgumentException("A parking lot can contain zones only.");
        }
        if (children.contains(component)) { //calling the same zone twice throw and exception
            throw new IllegalArgumentException("Zone is already in this lot.");
        }

        children.add(component);
    }

    public void remove(ParkingComponent component) { //can't removed unfound zone
        if (!children.remove(component)) {
            throw new IllegalArgumentException("Zone was not found in this lot.");
        }
    }

    @Override
    public List<ParkingComponent> getChildren() {
        // Callers can read the zones. Changes go through add and remove.   
        return Collections.unmodifiableList(children);
    }

    @Override
    public int getCapacity() {
        int totalCapacity = 0;
        for (ParkingComponent zone : children) {
            totalCapacity += zone.getCapacity();
        }
        return totalCapacity;
    }

    @Override
    public int getAvailableCount(LocalDateTime start, LocalDateTime end) {
        // Each zone checks its own spaces for the same time period.
        int availableCount = 0;
        for (ParkingComponent zone : children) {
            availableCount += zone.getAvailableCount(start, end);
        }
        return availableCount;
    }

    @Override
    public ParkingSpaceIterator createIterator() {
        return new ParkingSpaceIterator(this);
    }

    public String getLotId() {
        return lotId;
    }

    public String getName() {
        return name;
    }

}
