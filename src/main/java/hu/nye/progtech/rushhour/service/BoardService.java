package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.MoveCommand;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A Rush Hour jatek uzleti logikaja: lepeselemzes, csusztatas es gyozelmi feltetel.
 */
public class BoardService {

    public boolean isValidMove(Board board, MoveCommand command) {
        if (board == null || command == null) {
            return false;
        }
        Vehicle vehicle = board.getVehicle(command.getVehicleId());
        if (vehicle == null) {
            return false;
        }
        if (!isDirectionCompatible(vehicle.getOrientation(), command.getDirection())) {
            return false;
        }

        Set<Position> occupiedByOthers = getOccupiedByOthers(board, vehicle.getId());
        int dRow = getRowDelta(command.getDirection());
        int dCol = getColDelta(command.getDirection());

        for (int step = 1; step <= command.getSteps(); step++) {
            Position candidateStart = new Position(
                    vehicle.getStartPosition().getRow() + dRow * step,
                    vehicle.getStartPosition().getCol() + dCol * step
            );
            Vehicle candidateVehicle = vehicle.withPosition(candidateStart);
            for (Position pos : candidateVehicle.getOccupiedPositions()) {
                if (pos.getRow() < 0 || pos.getRow() >= board.getRows()
                        || pos.getCol() < 0 || pos.getCol() >= board.getCols()) {
                    return false;
                }
                if (occupiedByOthers.contains(pos)) {
                    return false;
                }
            }
        }
        return true;
    }

    public Board applyMove(Board board, MoveCommand command) {
        if (!isValidMove(board, command)) {
            throw new IllegalArgumentException("Ervenytelen lepes: " + command);
        }
        Vehicle vehicle = board.getVehicle(command.getVehicleId());
        int dRow = getRowDelta(command.getDirection());
        int dCol = getColDelta(command.getDirection());

        Position newPos = new Position(
                vehicle.getStartPosition().getRow() + dRow * command.getSteps(),
                vehicle.getStartPosition().getCol() + dCol * command.getSteps()
        );
        return board.withUpdatedVehicle(vehicle.withPosition(newPos));
    }

    public boolean hasHumanWon(Board board) {
        Vehicle humanCar = board.getVehicle('A');
        return humanCar != null && humanCar.getOccupiedPositions().contains(board.getHumanExit());
    }

    public boolean hasAiWon(Board board) {
        Vehicle aiCar = board.getVehicle('B');
        return aiCar != null && aiCar.getOccupiedPositions().contains(board.getAiExit());
    }

    public List<MoveCommand> getAllValidMoves(Board board) {
        List<MoveCommand> validMoves = new ArrayList<>();
        for (Vehicle vehicle : board.getVehicles().values()) {
            Direction[] dirs = vehicle.getOrientation() == Orientation.HORIZONTAL
                    ? new Direction[]{Direction.LEFT, Direction.RIGHT}
                    : new Direction[]{Direction.UP, Direction.DOWN};
            int maxDist = Math.max(board.getRows(), board.getCols());
            for (Direction dir : dirs) {
                for (int s = 1; s <= maxDist; s++) {
                    MoveCommand cmd = new MoveCommand(vehicle.getId(), dir, s);
                    if (isValidMove(board, cmd)) {
                        validMoves.add(cmd);
                    } else {
                        break;
                    }
                }
            }
        }
        return validMoves;
    }

    private boolean isDirectionCompatible(Orientation orientation, Direction direction) {
        if (orientation == Orientation.HORIZONTAL) {
            return direction == Direction.LEFT || direction == Direction.RIGHT;
        }
        return direction == Direction.UP || direction == Direction.DOWN;
    }

    private Set<Position> getOccupiedByOthers(Board board, char excludedId) {
        Set<Position> occupied = new HashSet<>();
        for (Vehicle v : board.getVehicles().values()) {
            if (v.getId() != excludedId) {
                occupied.addAll(v.getOccupiedPositions());
            }
        }
        return occupied;
    }

    private int getRowDelta(Direction direction) {
        if (direction == Direction.UP) {
            return -1;
        }
        if (direction == Direction.DOWN) {
            return 1;
        }
        return 0;
    }

    private int getColDelta(Direction direction) {
        if (direction == Direction.LEFT) {
            return -1;
        }
        if (direction == Direction.RIGHT) {
            return 1;
        }
        return 0;
    }
}
