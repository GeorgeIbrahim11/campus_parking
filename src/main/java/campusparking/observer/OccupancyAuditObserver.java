package campusparking.observer;

import campusparking.parking.ParkingComponent;
import campusparking.reservation.Reservation;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OccupancyAuditObserver implements ParkingObserver{
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ParkingComponent parkingRoot;

    private final List<String> auditLog = new ArrayList<>();

    public OccupancyAuditObserver(ParkingComponent parkingRoot) {

        if (parkingRoot == null)
            throw new IllegalArgumentException("Parking root is required.");

        this.parkingRoot = parkingRoot;
    }

    @Override
    public void update(ParkingEvent event) {

        Reservation r = event.getReservation();

        int capacity = parkingRoot.getCapacity();

        int available = parkingRoot.getAvailableCount(
                r.getStartTime(),
                r.getEndTime()
        );

        int occupied = capacity - available;

        auditLog.add(event.getType()
                + " | reservation=" + r.getReservationId()
                + " | space=" + r.getSpace().getSpaceId()
                + " | period=" + r.getStartTime().format(FORMAT)
                + " to " + r.getEndTime().format(FORMAT)
                + " | occupied=" + occupied + "/" + capacity
                + " | available=" + available + "/" + capacity);
    }

    public List<String> getAuditLog() {

        return Collections.unmodifiableList(auditLog);
    }

}
