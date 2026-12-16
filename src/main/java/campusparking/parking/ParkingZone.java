package campusparking.parking;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A zone groups parking spaces in the Composite pattern. */
public class ParkingZone implements ParkingComponent {
    private final String zoneId;
    private final String name;
    private final List<ParkingComponent> children = new ArrayList<>();

    public ParkingZone(String zoneId, String name) {
        if (zoneId == null || zoneId.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Zone ID and name are required.");
        }

        this.zoneId = zoneId;
        this.name = name;
    }

    // Keeping only individual spaces here gives the hierarchy its three levels.
    public void add(ParkingComponent component) {
        if (!(component instanceof ParkingSpace)) {
            throw new IllegalArgumentException("A parking zone can contain parking spaces only.");
        }
        if (children.contains(component)) {
            throw new IllegalArgumentException("Space is already in this zone.");
        }

        children.add(component);
    }

    public void remove(ParkingComponent component) {
        if (!children.remove(component)) {
            throw new IllegalArgumentException("Space was not found in this zone.");
        }
    }

    @Override
    public List<ParkingComponent> getChildren() {
        // Callers can read the spaces. Changes go through add and remove.
        return Collections.unmodifiableList(children);
    }

    @Override
    public int getCapacity() {
        int totalCapacity = 0;
        for (ParkingComponent space : children) {
            totalCapacity += space.getCapacity();
        }
        return totalCapacity;
    }

    @Override
    public int getAvailableCount(LocalDateTime start, LocalDateTime end) {
        // Each space contributes one if it is free for the entire period.
        int availableCount = 0;
        for (ParkingComponent space : children) {
            availableCount += space.getAvailableCount(start, end);
        }
        return availableCount;
    }

    @Override
    public ParkingSpaceIterator createIterator() {
        return new ParkingSpaceIterator(this);
    }

    public String getZoneId() {
        return zoneId;
    }

    public String getName() {
        return name;
    }

}
