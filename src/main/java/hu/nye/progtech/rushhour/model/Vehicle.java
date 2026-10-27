package hu.nye.progtech.rushhour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Egy járművet reprezentáló immutábilis Value Object (VO).
 * A jármű helyét a bal felső (topLeft) koordinátája, hossza és tájolása határozza meg.
 */
public final class Vehicle {

    private final char id;
    private final Position topLeft;
    private final int length;
    private final Orientation orientation;

    public Vehicle(char id, Position topLeft, int length, Orientation orientation) {
        this.id = id;
        this.topLeft = topLeft;
        this.length = length;
        this.orientation = orientation;
    }

    public char getId() {
        return id;
    }

    public Position getTopLeft() {
        return topLeft;
    }

    public int getLength() {
        return length;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    /**
     * Visszaadja a jármű által elfoglalt összes mező pozícióját.
     */
    public List<Position> getOccupiedPositions() {
        List<Position> positions = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            if (orientation == Orientation.HORIZONTAL) {
                positions.add(new Position(topLeft.getRow(), topLeft.getCol() + i));
            } else {
                positions.add(new Position(topLeft.getRow() + i, topLeft.getCol()));
            }
        }
        return Collections.unmodifiableList(positions);
    }

    /**
     * Új Vehicle példányt ad vissza az elmozdított pozícióval (immutabilitás megőrzése).
     */
    public Vehicle moveTo(Position newTopLeft) {
        return new Vehicle(this.id, newTopLeft, this.length, this.orientation);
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
                && Objects.equals(topLeft, vehicle.topLeft)
                && orientation == vehicle.orientation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, topLeft, length, orientation);
    }

    @Override
    public String toString() {
        return "Vehicle{"
                + "id=" + id
                + ", topLeft=" + topLeft
                + ", length=" + length
                + ", orientation=" + orientation
                + '}';
    }
}
