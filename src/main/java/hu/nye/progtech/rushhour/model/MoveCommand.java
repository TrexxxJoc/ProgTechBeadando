package hu.nye.progtech.rushhour.model;

import java.util.Objects;

/**
 * Egy lepesi utasitast leiro immutabilis Value Object.
 */
public final class MoveCommand {
    private final char vehicleId;
    private final Direction direction;
    private final int steps;

    public MoveCommand(char vehicleId, Direction direction, int steps) {
        this.vehicleId = Character.toUpperCase(vehicleId);
        this.direction = Objects.requireNonNull(direction, "Az irany nem lehet null");
        if (steps <= 0) {
            throw new IllegalArgumentException("A lepesszamnak pozitivnak kell lennie");
        }
        this.steps = steps;
    }

    public char getVehicleId() {
        return vehicleId;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getSteps() {
        return steps;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MoveCommand that = (MoveCommand) o;
        return vehicleId == that.vehicleId && steps == that.steps && direction == that.direction;
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicleId, direction, steps);
    }

    @Override
    public String toString() {
        return vehicleId + " " + direction + " " + steps;
    }
}
