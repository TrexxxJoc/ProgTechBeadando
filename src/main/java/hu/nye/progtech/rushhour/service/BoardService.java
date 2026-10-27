package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A játéktábla üzleti logikájáért (alapértelmezett pálya betöltése, lépések ellenőrzése
 * és végrehajtása) felelős szolgáltatás osztály.
 */
public class BoardService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BoardService.class);

    /**
     * Létrehoz egy alapértelmezett 6x12-es Rush Hour pályát a két céljárművel (A és B)
     * valamint néhány akadállyal.
     */
    public Board createDefaultBoard() {
        LOGGER.info("Alapertelmezett 6x12-es Rush Hour palya letrehozasa.");
        List<Vehicle> defaultVehicles = Arrays.asList(
                new Vehicle('A', new Position(2, 1), 2, Orientation.HORIZONTAL),
                new Vehicle('B', new Position(3, 9), 2, Orientation.HORIZONTAL),
                new Vehicle('C', new Position(1, 4), 3, Orientation.VERTICAL),
                new Vehicle('D', new Position(2, 7), 2, Orientation.VERTICAL),
                new Vehicle('E', new Position(0, 2), 3, Orientation.HORIZONTAL),
                new Vehicle('F', new Position(4, 3), 2, Orientation.HORIZONTAL)
        );
        Position humanExit = new Position(2, 11);
        Position aiExit = new Position(3, 0);
        return new Board(6, 12, defaultVehicles, humanExit, aiExit);
    }

    /**
     * Ellenőrzi, hogy a megadott lépés szabályos-e az aktuális táblán.
     */
    public boolean isValidMove(Board board, Move move) {
        if (move == null || move.getSteps() <= 0) {
            return false;
        }
        Optional<Vehicle> vehicleOpt = board.findVehicleById(move.getVehicleId());
        if (vehicleOpt.isEmpty()) {
            LOGGER.warn("Nem talalhato jarmu ezzel az azonosítoval: {}", move.getVehicleId());
            return false;
        }

        Vehicle vehicle = vehicleOpt.get();
        if (!isDirectionCompatible(vehicle.getOrientation(), move.getDirection())) {
            LOGGER.warn("A(z) {} jarmu nem mozoghat {} iranyba!", vehicle.getId(), move.getDirection());
            return false;
        }

        for (int step = 1; step <= move.getSteps(); step++) {
            Position nextTopLeft = vehicle.getTopLeft().shift(
                    move.getDirection().getRowDelta() * step,
                    move.getDirection().getColDelta() * step
            );
            Vehicle steppedVehicle = vehicle.moveTo(nextTopLeft);

            for (Position pos : steppedVehicle.getOccupiedPositions()) {
                if (!board.isInside(pos) || isOccupiedByOther(board, pos, vehicle.getId())) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Végrehajtja a lépést a táblán, amennyiben az szabályos.
     */
    public boolean applyMove(Board board, Move move) {
        if (!isValidMove(board, move)) {
            return false;
        }
        Vehicle vehicle = board.findVehicleById(move.getVehicleId()).orElseThrow();
        Position newTopLeft = vehicle.getTopLeft().shift(
                move.getDirection().getRowDelta() * move.getSteps(),
                move.getDirection().getColDelta() * move.getSteps()
        );
        board.updateVehicle(vehicle.moveTo(newTopLeft));
        LOGGER.info("Sikeres lepes: {} -> {} ({} mezo)", move.getVehicleId(), move.getDirection(), move.getSteps());
        return true;
    }

    /**
     * Ellenőrzi, hogy a humán játékos ('A' céljármű) elérte-e a kijáratát.
     */
    public boolean isHumanWinner(Board board) {
        Optional<Vehicle> humanCar = board.findVehicleById('A');
        return humanCar.isPresent()
                && humanCar.get().getOccupiedPositions().contains(board.getHumanExit());
    }

    private boolean isDirectionCompatible(Orientation orientation, Direction direction) {
        if (orientation == Orientation.HORIZONTAL) {
            return direction == Direction.LEFT || direction == Direction.RIGHT;
        }
        return direction == Direction.UP || direction == Direction.DOWN;
    }

    private boolean isOccupiedByOther(Board board, Position pos, char currentVehicleId) {
        for (Vehicle v : board.getVehicles()) {
            if (v.getId() != currentVehicleId && v.getOccupiedPositions().contains(pos)) {
                return true;
            }
        }
        return false;
    }
}
