package campusparking.driver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Stores and looks up campus drivers and their vehicles. */
public class DriverRegistry {
    private final Map<String, Driver> drivers = new LinkedHashMap<>();

    public void registerDriver(Driver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("Driver is required.");
        }
        if (drivers.containsKey(driver.getDriverId())) {
            throw new IllegalArgumentException("Driver ID already exists: " + driver.getDriverId());
        }
        drivers.put(driver.getDriverId(), driver);
    }

    public Driver findDriver(String driverId) {
        Driver driver = drivers.get(driverId);
        if (driver == null) {
            throw new IllegalArgumentException("Driver not found: " + driverId);
        }
        return driver;
    }

    public void addVehicle(String driverId, Vehicle vehicle) {
        findDriver(driverId).addVehicle(vehicle);
    }

    public Vehicle findVehicle(String driverId, String plate) {
        Driver driver = findDriver(driverId);
        return driver.getVehicles().stream()
                .filter(v -> v.getPlateNumber().equalsIgnoreCase(plate))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Vehicle " + plate + " is not registered to driver " + driverId));
    }

    public List<Driver> getAllDrivers() {
        return Collections.unmodifiableList(new ArrayList<>(drivers.values()));
    }
}
