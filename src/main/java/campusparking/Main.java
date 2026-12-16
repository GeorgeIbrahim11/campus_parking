package campusparking;

import campusparking.driver.Driver;
import campusparking.driver.DriverCategory;
import campusparking.driver.DriverRegistry;
import campusparking.driver.StaffFeeStrategy;
import campusparking.driver.Vehicle;
import campusparking.driver.VehicleType;
import campusparking.driver.VisitorFeeStrategy;
import campusparking.mvc.ParkingController;
import campusparking.mvc.ParkingView;
import campusparking.observer.DriverNotificationObserver;
import campusparking.observer.OccupancyAuditObserver;
import campusparking.observer.ParkingEventPublisher;
import campusparking.parking.ParkingLot;
import campusparking.parking.ParkingSpace;
import campusparking.parking.ParkingZone;
import campusparking.parking.SpaceCategory;
import campusparking.reservation.ReservationService;

import java.math.BigDecimal;
import java.util.Scanner;

/** Application entry point (MVC Client). */
public class Main {
    public static void main(String[] args) {
        // Composite: the campus parking lot contains zones, and each zone contains spaces.
        ParkingLot campusLot = new ParkingLot("CAMPUS", "Campus Parking");

        ParkingZone zoneA = new ParkingZone("A", "Zone A");
        zoneA.add(new ParkingSpace("A1", SpaceCategory.STANDARD));
        zoneA.add(new ParkingSpace("A2", SpaceCategory.STAFF_ONLY));
        zoneA.add(new ParkingSpace("A3", SpaceCategory.VISITOR_ONLY));

        ParkingZone zoneB = new ParkingZone("B", "Zone B");
        zoneB.add(new ParkingSpace("B1", SpaceCategory.STANDARD));
        zoneB.add(new ParkingSpace("B2", SpaceCategory.STAFF_ONLY));
        zoneB.add(new ParkingSpace("B3", SpaceCategory.VISITOR_ONLY));

        campusLot.add(zoneA);
        campusLot.add(zoneB);

        // Sample drivers demonstrate both interchangeable fee strategies.
        DriverRegistry driverRegistry = new DriverRegistry();
        Driver staff = new Driver("D001", "Sara Ahmed", DriverCategory.STAFF,
                new StaffFeeStrategy(new BigDecimal("5.00")));
        staff.addVehicle(new Vehicle("ABC-123", VehicleType.CAR));
        driverRegistry.registerDriver(staff);

        Driver visitor = new Driver("D002", "Omar Ali", DriverCategory.VISITOR,
                new VisitorFeeStrategy(new BigDecimal("15.00")));
        visitor.addVehicle(new Vehicle("XYZ-789", VehicleType.CAR));
        driverRegistry.registerDriver(visitor);

        // Observer: two independent observers react to each successful reservation event.
        ParkingEventPublisher eventPublisher = new ParkingEventPublisher();
        DriverNotificationObserver notificationObserver = new DriverNotificationObserver();
        OccupancyAuditObserver auditObserver = new OccupancyAuditObserver(campusLot);
        eventPublisher.subscribe(notificationObserver);
        eventPublisher.subscribe(auditObserver);

        ReservationService reservationService = new ReservationService(campusLot, eventPublisher);
        ParkingView view = new ParkingView(new Scanner(System.in));
        ParkingController controller = new ParkingController(view, driverRegistry,
                reservationService, notificationObserver, auditObserver);

        System.out.println("\nSample accounts are ready:");
        System.out.println("STAFF   : D001 / vehicle ABC-123 / 5 EGP per hour");
        System.out.println("VISITOR : D002 / vehicle XYZ-789 / 15 EGP per hour");
        System.out.println("Spaces  : A1, A2, A3, B1, B2, B3");
        System.out.println("Date format: yyyy-MM-dd HH:mm\n");

        controller.run();
    }
}
