package hu.nye.progtech.rushhour.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.service.BoardService;
import org.junit.jupiter.api.Test;

class BoardRendererTest {

    @Test
    void testRenderShouldContainVehicleIdsAndExitLabelsWhenBoardRendered() {
        // Given
        BoardService boardService = new BoardService();
        Board board = boardService.createDefaultBoard();
        BoardRenderer underTest = new BoardRenderer();

        // When
        String output = underTest.render(board);

        // Then
        assertTrue(output.contains("A A"));
        assertTrue(output.contains("B B"));
        assertTrue(output.contains("[A KIJARAT]"));
        assertTrue(output.contains("[B KIJARAT]"));
    }
}
