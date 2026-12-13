package hu.nye.progtech.rushhour.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * A jatektabla allapotat tarolo osztaly.
 */
public final class Board {
    private final int rows;
    private final int cols;
    private final Position humanExit;
    private final Position aiExit;
    private final Map<Character, Vehicle> vehicles;

    public Board(int rows, int cols, Position humanExit, Position aiExit, Map<Character, Vehicle> vehicles) {
        if (rows < 3 || cols < 3) {
            throw new IllegalArgumentException("A tabla merete legalabb 3x3 kell legyen");
        }
        this.rows = rows;
        this.cols = cols;
        this.humanExit = Objects.requireNonNull(humanExit);
        this.aiExit = Objects.requireNonNull(aiExit);
        this.vehicles = Collections.unmodifiableMap(new LinkedHashMap<>(vehicles));
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public Position getHumanExit() {
        return humanExit;
    }

    public Position getAiExit() {
        return aiExit;
    }

    public Map<Character, Vehicle> getVehicles() {
        return vehicles;
    }

    public Vehicle getVehicle(char id) {
        return vehicles.get(Character.toUpperCase(id));
    }

    public Board withUpdatedVehicle(Vehicle updated) {
        Map<Character, Vehicle> copy = new LinkedHashMap<>(this.vehicles);
        copy.put(updated.getId(), updated);
        return new Board(this.rows, this.cols, this.humanExit, this.aiExit, copy);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Board board = (Board) o;
        return rows == board.rows
                && cols == board.cols
                && Objects.equals(humanExit, board.humanExit)
                && Objects.equals(aiExit, board.aiExit)
                && Objects.equals(vehicles, board.vehicles);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, cols, humanExit, aiExit, vehicles);
    }
}
