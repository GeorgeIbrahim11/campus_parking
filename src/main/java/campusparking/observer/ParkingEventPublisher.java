package campusparking.observer;
import java.util.ArrayList;
import java.util.List;

public class ParkingEventPublisher {
    private final List<ParkingObserver> observers = new ArrayList<>();

    public void subscribe(ParkingObserver observer) {
        if (observer == null)
            throw new IllegalArgumentException("Observer is required.");

        if (!observers.contains(observer))
            observers.add(observer);
    }

    public void unsubscribe(ParkingObserver observer) {
        observers.remove(observer);
    }
    public void notifyObservers(ParkingEvent event) {
        for (ParkingObserver observer : List.copyOf(observers)) {
            observer.update(event);
        }
    }
}
