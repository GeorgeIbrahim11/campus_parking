package campusparking.mvc;

import campusparking.driver.Driver;
import campusparking.driver.Vehicle;
import campusparking.parking.ParkingSpace;
import campusparking.reservation.Reservation;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** MVC View: handles console input and output only. */
public class ParkingView {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final Scanner scanner;

    public ParkingView(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showMenu() {
        System.out.println("\n========== CAMPUS PARKING MENU ==========");
        System.out.println("1. Register driver");
        System.out.println("2. Register vehicle");
        System.out.println("3. View available parking spaces");
        System.out.println("4. Reserve a parking space");
        System.out.println("5. Cancel reservation");
        System.out.println("6. Complete reservation");
        System.out.println("7. View all reservations");
        System.out.println("8. View registered drivers");
        System.out.println("9. Show driver notifications (Observer)");
        System.out.println("10. Show occupancy/audit log (Observer)");
        System.out.println("0. Exit");
        System.out.println("=========================================");
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public LocalDateTime readDateTime(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                return LocalDateTime.parse(value, DATE_FORMAT);
            } catch (DateTimeParseException ex) {
                showMessage("Invalid date/time. Use yyyy-MM-dd HH:mm, e.g. 2026-12-14 09:00.");
            }
        }
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showSpaces(List<ParkingSpace> spaces, LocalDateTime start, LocalDateTime end) {
        System.out.println("\nAvailable spaces from " + start.format(DATE_FORMAT)
                + " to " + end.format(DATE_FORMAT) + ":");
        if (spaces.isEmpty()) {
            System.out.println("No spaces are available for this period.");
            return;
        }
        System.out.printf("%-12s %-16s%n", "SPACE ID", "CATEGORY");
        System.out.println("----------------------------");
        for (ParkingSpace space : spaces) {
            System.out.printf("%-12s %-16s%n", space.getSpaceId(), space.getCategory());
        }
    }

    public void showReservation(Reservation reservation) {
        System.out.println("\nReservation created successfully:");
        System.out.println("Reservation ID : " + reservation.getReservationId());
        System.out.println("Driver         : " + reservation.getDriver().getName()
                + " (" + reservation.getDriver().getDriverId() + ")");
        System.out.println("Vehicle        : " + reservation.getVehicle().getPlateNumber());
        System.out.println("Parking space  : " + reservation.getSpace().getSpaceId());
        System.out.println("Start          : " + reservation.getStartTime().format(DATE_FORMAT));
        System.out.println("End            : " + reservation.getEndTime().format(DATE_FORMAT));
        System.out.println("Fee            : " + reservation.getFee().toPlainString() + " EGP");
        System.out.println("Status         : " + reservation.getStatus());
    }

    public void showReservations(List<Reservation> reservations) {
        System.out.println("\n================ ALL RESERVATIONS ================");
        if (reservations.isEmpty()) {
            System.out.println("No reservations have been created yet.");
            return;
        }
        System.out.printf("%-8s %-14s %-10s %-19s %-19s %-12s %-10s%n",
                "ID", "DRIVER", "SPACE", "START", "END", "FEE (EGP)", "STATUS");
        for (Reservation r : reservations) {
            System.out.printf("%-8s %-14s %-10s %-19s %-19s %-12s %-10s%n",
                    r.getReservationId(), r.getDriver().getName(), r.getSpace().getSpaceId(),
                    r.getStartTime().format(DATE_FORMAT), r.getEndTime().format(DATE_FORMAT),
                    r.getFee().toPlainString(), r.getStatus());
        }
    }

    public void showDrivers(List<Driver> drivers) {
        System.out.println("\n================ REGISTERED DRIVERS ================");
        if (drivers.isEmpty()) {
            System.out.println("No drivers registered.");
            return;
        }
        for (Driver driver : drivers) {
            System.out.println(driver.getDriverId() + " | " + driver.getName() + " | "
                    + driver.getCategory() + " | Vehicles: " + driver.getVehicles().size());
            for (Vehicle vehicle : driver.getVehicles()) {
                System.out.println("    - " + vehicle.getPlateNumber() + " (" + vehicle.getType() + ")");
            }
        }
    }

    public void showLog(String title, List<String> entries) {
        System.out.println("\n================ " + title + " ================");
        if (entries.isEmpty()) {
            System.out.println("No events recorded yet.");
            return;
        }
        for (String entry : entries) {
            System.out.println("- " + entry);
        }
    }
}
