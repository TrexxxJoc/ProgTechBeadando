package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BoardServiceTest {

    private BoardService underTest;

    @BeforeEach
    void setUp() {
        underTest = new BoardService();
    }

    @Test
    void testCreateDefaultBoardShouldReturnValidSixByTwelveBoardWhenCalled() {
        // Given - setUp

        // When
        Board board = underTest.createDefaultBoard();

        // Then
        assertNotNull(board);
        assertEquals(6, board.getRows());
        assertEquals(12, board.getCols());
        assertTrue(board.findVehicleById('A').isPresent());
        assertTrue(board.findVehicleById('B').isPresent());
    }

    @Test
    void testIsValidMoveShouldReturnTrueWhenPathIsClearForHorizontalVehicle() {
        // Given
        Board board = underTest.createDefaultBoard();
        Move move = new Move('A', Direction.RIGHT, 1);

        // When
        boolean result = underTest.isValidMove(board, move);

        // Then
        assertTrue(result);
    }

    @Test
    void testIsValidMoveShouldReturnFalseWhenMoveIsNullOrStepsNonPositive() {
        // Given
        Board board = underTest.createDefaultBoard();
        Move invalidMove = new Move('A', Direction.RIGHT, 0);

        // When & Then
        assertFalse(underTest.isValidMove(board, null));
        assertFalse(underTest.isValidMove(board, invalidMove));
    }

    @Test
    void testIsValidMoveShouldReturnFalseWhenVehicleDoesNotExist() {
        // Given
        Board board = underTest.createDefaultBoard();
        Move move = new Move('Z', Direction.RIGHT, 1);

        // When
        boolean result = underTest.isValidMove(board, move);

        // Then
        assertFalse(result);
    }

    @Test
    void testIsValidMoveShouldReturnFalseWhenHorizontalVehicleTriesToMoveVertically() {
        // Given
        Board board = underTest.createDefaultBoard();
        Move move = new Move('A', Direction.UP, 1);

        // When
        boolean result = underTest.isValidMove(board, move);

        // Then
        assertFalse(result);
    }

    @Test
    void testIsValidMoveShouldReturnFalseWhenVerticalVehicleTriesToMoveHorizontally() {
        // Given
        Board board = underTest.createDefaultBoard();
        Move move = new Move('C', Direction.LEFT, 1);

        // When
        boolean result = underTest.isValidMove(board, move);

        // Then
        assertFalse(result);
    }

    @Test
    void testIsValidMoveShouldReturnFalseWhenPathIsBlockedByAnotherVehicle() {
        // Given
        Board board = underTest.createDefaultBoard();
        // 'A' (2,1)-(2,2) jobbra 2 lépéssel beleütközik 'C'-be (ami a (2,4) mezőn is áll)
        Move move = new Move('A', Direction.RIGHT, 2);

        // When
        boolean result = underTest.isValidMove(board, move);

        // Then
        assertFalse(result);
    }

    @Test
    void testIsValidMoveShouldReturnFalseWhenVehicleMovesOutOfBounds() {
        // Given
        Board board = underTest.createDefaultBoard();
        Move move = new Move('A', Direction.LEFT, 5);

        // When
        boolean result = underTest.isValidMove(board, move);

        // Then
        assertFalse(result);
    }

    @Test
    void testApplyMoveShouldUpdateVehiclePositionWhenMoveIsValid() {
        // Given
        Board board = underTest.createDefaultBoard();
        Move move = new Move('A', Direction.RIGHT, 1);

        // When
        boolean applied = underTest.applyMove(board, move);

        // Then
        assertTrue(applied);
        Vehicle movedA = board.findVehicleById('A').orElseThrow();
        assertEquals(new Position(2, 2), movedA.getTopLeft());
    }

    @Test
    void testApplyMoveShouldReturnFalseWhenMoveIsInvalid() {
        // Given
        Board board = underTest.createDefaultBoard();
        Move move = new Move('A', Direction.UP, 1);

        // When
        boolean applied = underTest.applyMove(board, move);

        // Then
        assertFalse(applied);
    }

    @Test
    void testIsHumanWinnerShouldReturnTrueWhenCarAReachesHumanExit() {
        // Given
        Vehicle winningCar = new Vehicle('A', new Position(2, 10), 2, Orientation.HORIZONTAL);
        Board board = new Board(6, 12, Collections.singletonList(winningCar), new Position(2, 11), new Position(3, 0));

        // When
        boolean winner = underTest.isHumanWinner(board);

        // Then
        assertTrue(winner);
    }
}
