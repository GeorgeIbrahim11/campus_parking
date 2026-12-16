package campusparking.observer;

import campusparking.reservation.Reservation;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DriverNotificationObserver implements  ParkingObserver{
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final List<String> notifications = new ArrayList<>();

    @Override
    public void update(ParkingEvent event) {

        Reservation r = event.getReservation();

        String action = switch (event.getType()) {

            case CREATED -> "created";

            case CANCELLED -> "cancelled";

            case COMPLETED -> "completed";
        };

        notifications.add("To " + r.getDriver().getName()
                + ": reservation " + r.getReservationId()
                + " was " + action
                + " for space " + r.getSpace().getSpaceId()
                + " (" + r.getStartTime().format(FORMAT)
                + " - " + r.getEndTime().format(FORMAT) + ").");
    }

    public List<String> getNotifications() {

        return Collections.unmodifiableList(notifications);
    }
}
