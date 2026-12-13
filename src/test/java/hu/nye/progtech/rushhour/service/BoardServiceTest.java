package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.MoveCommand;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardServiceTest {

    private BoardService boardService;
    private Board board;

    @BeforeEach
    void setUp() {
        boardService = new BoardService();
        Map<Character, Vehicle> vehicles = new LinkedHashMap<>();
        vehicles.put('A', new Vehicle('A', new Position(2, 1), 2, Orientation.HORIZONTAL));
        vehicles.put('B', new Vehicle('B', new Position(3, 4), 2, Orientation.HORIZONTAL));
        vehicles.put('C', new Vehicle('C', new Position(1, 4), 2, Orientation.VERTICAL));
        board = new Board(6, 6, new Position(2, 5), new Position(3, 0), vehicles);
    }

    @Test
    void testIsValidMoveShouldReturnTrueForValidLongHorizontalSlide() {
        MoveCommand cmd = new MoveCommand('A', Direction.RIGHT, 1);
        assertTrue(boardService.isValidMove(board, cmd));
    }

    @Test
    void testIsValidMoveShouldReturnFalseWhenBlockedByOtherVehicle() {
        // C is at (1,4) and (2,4), so A cannot move to col 4
        MoveCommand cmd = new MoveCommand('A', Direction.RIGHT, 3);
        assertFalse(boardService.isValidMove(board, cmd));
    }

    @Test
    void testIsValidMoveShouldReturnFalseForWrongOrientation() {
        MoveCommand cmd = new MoveCommand('A', Direction.UP, 1);
        assertFalse(boardService.isValidMove(board, cmd));
        MoveCommand verticalWrong = new MoveCommand('C', Direction.LEFT, 1);
        assertFalse(boardService.isValidMove(board, verticalWrong));
    }

    @Test
    void testIsValidMoveShouldReturnFalseWhenOutOfBoundsOrUnknownVehicle() {
        assertFalse(boardService.isValidMove(board, new MoveCommand('A', Direction.LEFT, 2)));
        assertFalse(boardService.isValidMove(board, new MoveCommand('Z', Direction.RIGHT, 1)));
        assertFalse(boardService.isValidMove(null, new MoveCommand('A', Direction.RIGHT, 1)));
        assertFalse(boardService.isValidMove(board, null));
    }

    @Test
    void testApplyMoveShouldUpdateVehiclePositionAndDetectHumanWin() {
        // Move C down out of the way: C from (1,4)-(2,4) -> down 2 -> (3,4) blocked by B, so move C up 1 to (0,4)-(1,4)
        Board afterC = boardService.applyMove(board, new MoveCommand('C', Direction.UP, 1));
        assertEquals(new Position(0, 4), afterC.getVehicle('C').getStartPosition());

        Board afterA = boardService.applyMove(afterC, new MoveCommand('A', Direction.RIGHT, 3));
        assertTrue(boardService.hasHumanWon(afterA));
        assertFalse(boardService.hasAiWon(afterA));
    }

    @Test
    void testApplyMoveShouldDetectAiWinWhenBReachesLeftExit() {
        Board afterB = boardService.applyMove(board, new MoveCommand('B', Direction.LEFT, 4));
        assertTrue(boardService.hasAiWon(afterB));
    }

    @Test
    void testApplyMoveShouldThrowExceptionWhenMoveInvalid() {
        MoveCommand invalid = new MoveCommand('A', Direction.DOWN, 1);
        assertThrows(IllegalArgumentException.class, () -> boardService.applyMove(board, invalid));
    }

    @Test
    void testGetAllValidMovesShouldReturnNonEmptyList() {
        assertFalse(boardService.getAllValidMoves(board).isEmpty());
    }
}
