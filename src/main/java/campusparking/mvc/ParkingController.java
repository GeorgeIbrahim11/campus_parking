package campusparking.mvc;

import campusparking.driver.Driver;
import campusparking.driver.DriverCategory;
import campusparking.driver.DriverRegistry;
import campusparking.driver.FeeStrategy;
import campusparking.driver.StaffFeeStrategy;
import campusparking.driver.Vehicle;
import campusparking.driver.VehicleType;
import campusparking.driver.VisitorFeeStrategy;
import campusparking.observer.DriverNotificationObserver;
import campusparking.observer.OccupancyAuditObserver;
import campusparking.parking.ParkingSpace;
import campusparking.reservation.Reservation;
import campusparking.reservation.ReservationService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** MVC Controller: receives user actions and coordinates the model. */
public class ParkingController {
    private final ParkingView view;
    private final DriverRegistry driverRegistry;
    private final ReservationService reservationService;
    private final DriverNotificationObserver notificationObserver;
    private final OccupancyAuditObserver auditObserver;

    public ParkingController(ParkingView view,
                             DriverRegistry driverRegistry,
                             ReservationService reservationService,
                             DriverNotificationObserver notificationObserver,
                             OccupancyAuditObserver auditObserver) {
        this.view = view;
        this.driverRegistry = driverRegistry;
        this.reservationService = reservationService;
        this.notificationObserver = notificationObserver;
        this.auditObserver = auditObserver;
    }

    public void run() {
        boolean running = true;
        view.showMessage("Welcome to Campus Parking Management.");
        while (running) {
            view.showMenu();
            String choice = view.readLine("Choose an option: ").trim();
            try {
                switch (choice) {
                    case "1" -> registerDriverFromInput();
                    case "2" -> registerVehicleFromInput();
                    case "3" -> showAvailableSpaces(readDateTime("Start time"), readDateTime("End time"));
                    case "4" -> reserveSpaceFromInput();
                    case "5" -> cancelReservationFromInput();
                    case "6" -> completeReservationFromInput();
                    case "7" -> view.showReservations(reservationService.getAllReservations());
                    case "8" -> view.showDrivers(driverRegistry.getAllDrivers());
                    case "9" -> view.showLog("DRIVER NOTIFICATIONS", notificationObserver.getNotifications());
                    case "10" -> view.showLog("OCCUPANCY / AUDIT LOG", auditObserver.getAuditLog());
                    case "0" -> running = false;
                    default -> view.showMessage("Invalid menu option. Please choose again.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                view.showMessage("Operation failed: " + ex.getMessage());
            } catch (Exception ex) {
                view.showMessage("Unexpected error: " + ex.getMessage());
            }
        }
        view.showMessage("Thank you for using Campus Parking Management.");
    }

    // Methods exposed by the controller (MVC boundary).
    public void registerDriver(Driver driver) {
        driverRegistry.registerDriver(driver);
    }

    public void registerVehicle(String driverId, Vehicle vehicle) {
        driverRegistry.addVehicle(driverId, vehicle);
    }

    public void showAvailableSpaces(LocalDateTime start, LocalDateTime end) {
        List<ParkingSpace> spaces = reservationService.getAvailableSpaces(start, end);
        view.showSpaces(spaces, start, end);
    }

    public Reservation reserveSpace(String driverId, String vehiclePlate,
                                    String spaceId, LocalDateTime start, LocalDateTime end) {
        Driver driver = driverRegistry.findDriver(driverId);
        Vehicle vehicle = driverRegistry.findVehicle(driverId, vehiclePlate);
        ParkingSpace space = reservationService.findSpaceById(spaceId);
        Reservation reservation = reservationService.createReservation(driver, vehicle, space, start, end);
        view.showReservation(reservation);
        return reservation;
    }

    public void cancelReservation(String reservationId) {
        reservationService.cancelReservation(reservationId);
        view.showMessage("Reservation " + reservationId + " cancelled. Its space has been released.");
    }

    public void completeReservation(String reservationId) {
        reservationService.completeReservation(reservationId);
        view.showMessage("Reservation " + reservationId + " completed. Its space has been released.");
    }

    private void registerDriverFromInput() {
        String id = view.readLine("Driver ID: ");
        String name = view.readLine("Driver name: ");
        DriverCategory category = readEnum("Driver category (STAFF/VISITOR): ", DriverCategory.class);
        FeeStrategy strategy = category == DriverCategory.STAFF
                ? new StaffFeeStrategy(new BigDecimal("5.00"))
                : new VisitorFeeStrategy(new BigDecimal("15.00"));
        registerDriver(new Driver(id, name, category, strategy));
        view.showMessage("Driver registered successfully.");
    }

    private void registerVehicleFromInput() {
        String driverId = view.readLine("Driver ID: ");
        String plate = view.readLine("Vehicle plate: ");
        VehicleType type = readEnum("Vehicle type (CAR/MOTORCYCLE): ", VehicleType.class);
        registerVehicle(driverId, new Vehicle(plate, type));
        view.showMessage("Vehicle registered successfully.");
    }

    private void reserveSpaceFromInput() {
        String driverId = view.readLine("Driver ID: ");
        String plate = view.readLine("Vehicle plate: ");
        String spaceId = view.readLine("Parking space ID: ");
        LocalDateTime start = readDateTime("Start time");
        LocalDateTime end = readDateTime("End time");
        reserveSpace(driverId, plate, spaceId, start, end);
    }

    private void cancelReservationFromInput() {
        String id = view.readLine("Reservation ID: ");
        cancelReservation(id);
    }

    private void completeReservationFromInput() {
        String id = view.readLine("Reservation ID: ");
        completeReservation(id);
    }

    private LocalDateTime readDateTime(String label) {
        return view.readDateTime(label + " (yyyy-MM-dd HH:mm): ");
    }

    private <E extends Enum<E>> E readEnum(String prompt, Class<E> enumType) {
        while (true) {
            String value = view.readLine(prompt).trim().toUpperCase();
            try {
                return Enum.valueOf(enumType, value);
            } catch (IllegalArgumentException ex) {
                view.showMessage("Invalid value. Allowed values: " + String.join(", ",
                        java.util.Arrays.stream(enumType.getEnumConstants()).map(Enum::name).toList()));
            }
        }
    }
}
