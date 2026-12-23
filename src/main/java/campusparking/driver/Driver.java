package campusparking.driver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Driver model. The fee policy is injected and can be replaced at runtime (Strategy). */
public class Driver {
    private final String driverId;
    private final String name;
    private final DriverCategory category;
    private FeeStrategy feeStrategy;
    private final List<Vehicle> vehicles = new ArrayList<>();

    public Driver(String driverId, String name, DriverCategory category, FeeStrategy feeStrategy) {
        this.driverId = requireText(driverId, "Driver ID");
        this.name = requireText(name, "Driver name");
        this.category = Objects.requireNonNull(category, "Driver category is required.");
        this.feeStrategy = Objects.requireNonNull(feeStrategy, "Fee strategy is required.");
    }

    public void addVehicle(Vehicle vehicle) {
        Objects.requireNonNull(vehicle, "Vehicle is required.");

        for (Vehicle v : vehicles) {
            if (v.getPlateNumber().equalsIgnoreCase(vehicle.getPlateNumber())) {
                throw new IllegalArgumentException(
                        "This vehicle is already registered to the driver."
                );
            }
        }

        vehicles.add(vehicle);
    }

    public boolean ownsVehicle(Vehicle vehicle) {
        for (Vehicle v : vehicles) {
            if (v.getPlateNumber().equalsIgnoreCase(vehicle.getPlateNumber())) {
                return true;
            }
        }

        return false;
    }

    //GETTERS
    public String getDriverId() { return driverId; }
    public String getName() { return name; }
    public DriverCategory getCategory() { return category; }
    public FeeStrategy getFeeStrategy() { return feeStrategy; }

    public void setFeeStrategy(FeeStrategy feeStrategy) {
        this.feeStrategy = Objects.requireNonNull(feeStrategy, "Fee strategy is required.");
    }

    public List<Vehicle> getVehicles() {
        return Collections.unmodifiableList(vehicles);
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " cannot be empty.");
        }
        return value.trim();
    }
}
