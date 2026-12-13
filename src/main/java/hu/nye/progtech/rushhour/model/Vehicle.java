package hu.nye.progtech.rushhour.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Immutabilis jarmu Value Object.
 */
public final class Vehicle {
    private final char id;
    private final Position startPosition;
    private final int length;
    private final Orientation orientation;

    public Vehicle(char id, Position startPosition, int length, Orientation orientation) {
        this.id = Character.toUpperCase(id);
        this.startPosition = Objects.requireNonNull(startPosition, "A kezdo pozicio nem lehet null");
        if (length < 1) {
            throw new IllegalArgumentException("A jarmu hossza legalabb 1 kell legyen");
        }
        this.length = length;
        this.orientation = Objects.requireNonNull(orientation, "Az orientacio nem lehet null");
    }

    public char getId() {
        return id;
    }

    public Position getStartPosition() {
        return startPosition;
    }

    public int getLength() {
        return length;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public Vehicle withPosition(Position newPosition) {
        return new Vehicle(this.id, newPosition, this.length, this.orientation);
    }

    public List<Position> getOccupiedPositions() {
        List<Position> positions = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            if (orientation == Orientation.HORIZONTAL) {
                positions.add(new Position(startPosition.getRow(), startPosition.getCol() + i));
            } else {
                positions.add(new Position(startPosition.getRow() + i, startPosition.getCol()));
            }
        }
        return positions;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Vehicle vehicle = (Vehicle) o;
        return id == vehicle.id
                && length == vehicle.length
                && Objects.equals(startPosition, vehicle.startPosition)
                && orientation == vehicle.orientation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, startPosition, length, orientation);
    }

    @Override
    public String toString() {
        return id + " " + startPosition.getRow() + " " + startPosition.getCol() + " " + length + " " + orientation;
    }
}
