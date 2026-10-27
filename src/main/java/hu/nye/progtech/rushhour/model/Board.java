package hu.nye.progtech.rushhour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * A játéktábla aktuális állapotát leíró osztály .
 */
public class Board {

    private final int rows;
    private final int cols;
    private final List<Vehicle> vehicles;
    private final Position humanExit;
    private final Position aiExit;

    public Board(int rows, int cols, List<Vehicle> vehicles, Position humanExit, Position aiExit) {
        this.rows = rows;
        this.cols = cols;
        this.vehicles = new ArrayList<>(vehicles);
        this.humanExit = humanExit;
        this.aiExit = aiExit;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public List<Vehicle> getVehicles() {
        return Collections.unmodifiableList(vehicles);
    }

    public Position getHumanExit() {
        return humanExit;
    }

    public Position getAiExit() {
        return aiExit;
    }

    public Optional<Vehicle> findVehicleById(char id) {
        char upperId = Character.toUpperCase(id);
        for (Vehicle v : vehicles) {
            if (Character.toUpperCase(v.getId()) == upperId) {
                return Optional.of(v);
            }
        }
        return Optional.empty();
    }

    public void updateVehicle(Vehicle updatedVehicle) {
        for (int i = 0; i < vehicles.size(); i++) {
            if (vehicles.get(i).getId() == updatedVehicle.getId()) {
                vehicles.set(i, updatedVehicle);
                return;
            }
        }
    }

    public boolean isInside(Position pos) {
        return pos.getRow() >= 0 && pos.getRow() < rows
                && pos.getCol() >= 0 && pos.getCol() < cols;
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
                && Objects.equals(vehicles, board.vehicles)
                && Objects.equals(humanExit, board.humanExit)
                && Objects.equals(aiExit, board.aiExit);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, cols, vehicles, humanExit, aiExit);
    }

    @Override
    public String toString() {
        return "Board{"
                + "rows=" + rows
                + ", cols=" + cols
                + ", vehiclesCount=" + vehicles.size()
                + ", humanExit=" + humanExit
                + ", aiExit=" + aiExit
                + '}';
    }
}
