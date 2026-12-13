package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.MoveCommand;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Vehicle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Gep AI jatekos: veletlenszeruen valaszt egy mozdithato jarmuvet es egy ervenyes lepest.
 */
public class AiPlayerService {
    private final BoardService boardService;
    private final Random random;

    public AiPlayerService(BoardService boardService) {
        this(boardService, new Random());
    }

    public AiPlayerService(BoardService boardService, Random random) {
        this.boardService = boardService;
        this.random = random;
    }

    public MoveCommand chooseMove(Board board) {
        List<Vehicle> vehicles = new ArrayList<>(board.getVehicles().values());
        if (vehicles.isEmpty()) {
            return null;
        }
        List<MoveCommand> allValid = boardService.getAllValidMoves(board);
        if (allValid.isEmpty()) {
            return null;
        }

        while (true) {
            Vehicle chosen = vehicles.get(random.nextInt(vehicles.size()));
            List<MoveCommand> vehicleMoves = getValidMovesForVehicle(board, chosen);
            if (!vehicleMoves.isEmpty()) {
                return vehicleMoves.get(random.nextInt(vehicleMoves.size()));
            }
        }
    }

    private List<MoveCommand> getValidMovesForVehicle(Board board, Vehicle vehicle) {
        List<MoveCommand> moves = new ArrayList<>();
        Direction[] dirs = vehicle.getOrientation() == Orientation.HORIZONTAL
                ? new Direction[]{Direction.LEFT, Direction.RIGHT}
                : new Direction[]{Direction.UP, Direction.DOWN};
        int maxSteps = Math.max(board.getRows(), board.getCols());
        for (Direction dir : dirs) {
            for (int step = 1; step <= maxSteps; step++) {
                MoveCommand cmd = new MoveCommand(vehicle.getId(), dir, step);
                if (boardService.isValidMove(board, cmd)) {
                    moves.add(cmd);
                } else {
                    break;
                }
            }
        }
        return moves;
    }
}
