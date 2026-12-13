package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.MoveCommand;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandParserAndAiTest {

    @Test
    void testParseMoveShouldParseValidInput() {
        CommandParser parser = new CommandParser();
        MoveCommand cmd = parser.parseMove("a right 3");
        assertEquals('A', cmd.getVehicleId());
        assertEquals(Direction.RIGHT, cmd.getDirection());
        assertEquals(3, cmd.getSteps());
    }

    @Test
    void testParseMoveShouldTrimSpacesAndHandleUppercase() {
        CommandParser parser = new CommandParser();
        MoveCommand cmd = parser.parseMove("   B   LEFT   2   ");
        assertEquals('B', cmd.getVehicleId());
        assertEquals(Direction.LEFT, cmd.getDirection());
        assertEquals(2, cmd.getSteps());
    }

    @Test
    void testParseMoveShouldThrowOnInvalidInputs() {
        CommandParser parser = new CommandParser();
        assertThrows(IllegalArgumentException.class, () -> parser.parseMove(""));
        assertThrows(IllegalArgumentException.class, () -> parser.parseMove(null));
        assertThrows(IllegalArgumentException.class, () -> parser.parseMove("A RIGHT"));
        assertThrows(IllegalArgumentException.class, () -> parser.parseMove("12 RIGHT 1"));
        assertThrows(IllegalArgumentException.class, () -> parser.parseMove("AB RIGHT 1"));
        assertThrows(IllegalArgumentException.class, () -> parser.parseMove("A DIAGONAL 1"));
        assertThrows(IllegalArgumentException.class, () -> parser.parseMove("A RIGHT abc"));
    }

    @Test
    void testAiPlayerServiceShouldChooseValidMove() {
        BoardService boardService = new BoardService();
        AiPlayerService aiService = new AiPlayerService(boardService, new Random(42));

        Map<Character, Vehicle> vehicles = new LinkedHashMap<>();
        vehicles.put('A', new Vehicle('A', new Position(2, 1), 2, Orientation.HORIZONTAL));
        vehicles.put('B', new Vehicle('B', new Position(3, 4), 2, Orientation.HORIZONTAL));
        vehicles.put('C', new Vehicle('C', new Position(0, 4), 2, Orientation.VERTICAL));
        Board board = new Board(6, 12, new Position(2, 11), new Position(3, 0), vehicles);

        MoveCommand aiMove = aiService.chooseMove(board);
        assertNotNull(aiMove);
        assertTrue(boardService.isValidMove(board, aiMove));
    }

    @Test
    void testAiPlayerServiceShouldReturnNullWhenNoVehiclesOrNoMoves() {
        BoardService boardService = new BoardService();
        AiPlayerService aiService = new AiPlayerService(boardService);
        Board emptyBoard = new Board(6, 12, new Position(2, 11), new Position(3, 0), Map.of());
        assertNull(aiService.chooseMove(emptyBoard));

        Map<Character, Vehicle> boxed = new LinkedHashMap<>();
        boxed.put('A', new Vehicle('A', new Position(0, 0), 1, Orientation.HORIZONTAL));
        boxed.put('B', new Vehicle('B', new Position(0, 1), 1, Orientation.HORIZONTAL));
        boxed.put('C', new Vehicle('C', new Position(0, 2), 1, Orientation.HORIZONTAL));
        Board blockedBoard = new Board(3, 3, new Position(0, 2), new Position(1, 0), boxed);
        assertNull(aiService.chooseMove(blockedBoard));
    }

    @Test
    void testBoardServiceShouldHandleUpDownLeftAndNoWin() {
        BoardService boardService = new BoardService();
        Map<Character, Vehicle> vehicles = new LinkedHashMap<>();
        vehicles.put('A', new Vehicle('A', new Position(2, 0), 2, Orientation.HORIZONTAL));
        vehicles.put('B', new Vehicle('B', new Position(2, 5), 2, Orientation.HORIZONTAL));
        vehicles.put('C', new Vehicle('C', new Position(3, 2), 2, Orientation.VERTICAL));
        Board board = new Board(6, 12, new Position(2, 11), new Position(3, 0), vehicles);

        assertFalse(boardService.hasHumanWon(board));
        assertFalse(boardService.hasAiWon(board));

        Board afterUp = boardService.applyMove(board, new MoveCommand('C', Direction.UP, 2));
        assertEquals(new Position(1, 2), afterUp.getVehicle('C').getStartPosition());

        Board afterDown = boardService.applyMove(afterUp, new MoveCommand('C', Direction.DOWN, 1));
        assertEquals(new Position(2, 2), afterDown.getVehicle('C').getStartPosition());

        Board afterLeft = boardService.applyMove(afterDown, new MoveCommand('B', Direction.LEFT, 1));
        assertEquals(new Position(2, 4), afterLeft.getVehicle('B').getStartPosition());
    }

    @Test
    void testGameShouldHandleCommandsAndExitCleanly() {
        String simulatedInput = "\nhelp\nscores\ninvalid_cmd\nexit\n";
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(simulatedInput.getBytes()));
            System.setOut(new PrintStream(outContent));
            Game game = new Game();
            game.start();
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        String output = outContent.toString();
        assertTrue(output.contains("HIGH SCORE TABLAZAT"));
        assertTrue(output.contains("Hiba:"));
        assertTrue(output.contains("Kilepes a jatekbol."));
    }
}