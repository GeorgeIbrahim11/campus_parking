package campusparking.driver;

import java.util.Objects;

public class Vehicle {
    private final String plateNumber;
    private final VehicleType type;

    public Vehicle(String plateNumber, VehicleType type) {
        if (plateNumber == null || plateNumber.isBlank()) {
            throw new IllegalArgumentException("Vehicle plate cannot be empty.");
        }
        this.plateNumber = plateNumber.trim().toUpperCase();
        this.type = Objects.requireNonNull(type, "Vehicle type is required.");
    }

    public String getPlateNumber() { return plateNumber; }
    public VehicleType getType() { return type; }
}
