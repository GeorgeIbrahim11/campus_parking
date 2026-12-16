package campusparking.parking;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

/** Visits the spaces in each zone before moving to the next zone. */
public class ParkingSpaceIterator implements Iterator<ParkingSpace> {
    // The stack remembers where to resume in each parent as we visit its children.
    private final Deque<Iterator<ParkingComponent>> childIterators = new ArrayDeque<>();
    // Keep the next result ready so repeated hasNext() calls leave it in place.
    private ParkingSpace nextSpace;

    public ParkingSpaceIterator(ParkingComponent root) {
        if (root == null) {
            throw new IllegalArgumentException("Iterator root is required.");
        }
        // Starting from a single space gives the iterator exactly one result.
        if (root instanceof ParkingSpace) {
            nextSpace = (ParkingSpace) root;
        } else {
            childIterators.push(root.getChildren().iterator());
            prepareNext();
        }
    }

    @Override
    public boolean hasNext() {
        prepareNext();
        return nextSpace != null;
    }

    @Override
    public ParkingSpace next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more parking spaces.");
        }
        ParkingSpace currentSpace = nextSpace;
        nextSpace = null;
        prepareNext();
        return currentSpace;
    }

    private void prepareNext() {
        while (nextSpace == null && !childIterators.isEmpty()) {
            Iterator<ParkingComponent> currentChildren = childIterators.peek();
            if (!currentChildren.hasNext()) {
                // This group is finished. Resume with the group below it on the stack.
                childIterators.pop();
                continue;
            }

            ParkingComponent component = currentChildren.next();
            if (component instanceof ParkingSpace) {
                nextSpace = (ParkingSpace) component;
            } else if (!component.getChildren().isEmpty()) {
                // Visit this group before continuing with its siblings.
                childIterators.push(component.getChildren().iterator());
            }
        }
    }
}
