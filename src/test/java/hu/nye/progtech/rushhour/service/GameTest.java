package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.ui.BoardRenderer;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.Optional;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GameTest {

    @Mock
    private BoardService boardService;

    @Mock
    private CommandParser commandParser;

    @Mock
    private BoardRenderer boardRenderer;

    @Test
    void testStartShouldProcessCommandsAndExitWhenPlayerWins() {
        // Given
        String userInput = "TesztElek\nhibas_parancs\nA RIGHT 1\n";
        Scanner scanner = new Scanner(userInput);
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outContent);

        Board dummyBoard = new Board(6, 12, Collections.emptyList(), new Position(2, 11), new Position(3, 0));
        Move validMove = new Move('A', Direction.RIGHT, 1);

        when(boardService.createDefaultBoard()).thenReturn(dummyBoard);
        when(boardRenderer.render(dummyBoard)).thenReturn("TABLA_RAJZ\n");
        when(commandParser.parseMove("hibas_parancs")).thenReturn(Optional.empty());
        when(commandParser.parseMove("A RIGHT 1")).thenReturn(Optional.of(validMove));
        when(boardService.applyMove(dummyBoard, validMove)).thenReturn(true);
        when(boardService.isHumanWinner(dummyBoard)).thenReturn(true);

        Game underTest = new Game(boardService, commandParser, boardRenderer, scanner, out);

        // When
        underTest.start();

        // Then
        verify(boardService).createDefaultBoard();
        verify(boardService).applyMove(any(), any());
        String output = outContent.toString();
        assertTrue(output.contains("TesztElek"));
        assertTrue(output.contains("Hibas parancs formatum"));
        assertTrue(output.contains("Gratulalunk"));
    }

    @Test
    void testStartShouldExitImmediatelyWhenUserTypesExit() {
        // Given
        String userInput = "\nexit\n";
        Scanner scanner = new Scanner(userInput);
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outContent);

        Board dummyBoard = new Board(6, 12, Collections.emptyList(), new Position(2, 11), new Position(3, 0));
        when(boardService.createDefaultBoard()).thenReturn(dummyBoard);
        when(boardRenderer.render(dummyBoard)).thenReturn("TABLA\n");

        Game underTest = new Game(boardService, commandParser, boardRenderer, scanner, out);

        // When
        underTest.start();

        // Then
        String output = outContent.toString();
        assertTrue(output.contains("Jatek befejezve"));
    }
}
