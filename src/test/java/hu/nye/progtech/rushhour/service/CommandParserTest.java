package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CommandParserTest {

    private CommandParser underTest;

    @BeforeEach
    void setUp() {
        underTest = new CommandParser();
    }

    @Test
    void testParseMoveShouldReturnMoveWhenValidEnglishCommandIsGiven() {
        // Given
        String input = "a right 2";

        // When
        Optional<Move> result = underTest.parseMove(input);

        // Then
        assertTrue(result.isPresent());
        assertEquals(new Move('A', Direction.RIGHT, 2), result.get());
    }

    @Test
    void testParseMoveShouldSupportAllDirectionsWhenShortOrHungarianCommandsGiven() {
        // Given & When & Then
        assertEquals(Direction.UP, underTest.parseMove("C UP 1").orElseThrow().getDirection());
        assertEquals(Direction.DOWN, underTest.parseMove("C LE 2").orElseThrow().getDirection());
        assertEquals(Direction.LEFT, underTest.parseMove("A BAL 1").orElseThrow().getDirection());
        assertEquals(Direction.RIGHT, underTest.parseMove("A J 1").orElseThrow().getDirection());
    }

    @Test
    void testParseMoveShouldReturnEmptyWhenInputIsNullOrInvalid() {
        // Given & When & Then
        assertTrue(underTest.parseMove(null).isEmpty());
        assertTrue(underTest.parseMove("   ").isEmpty());
        assertTrue(underTest.parseMove("A RIGHT").isEmpty());
        assertTrue(underTest.parseMove("AB RIGHT 2").isEmpty());
        assertTrue(underTest.parseMove("A INVALID 2").isEmpty());
        assertTrue(underTest.parseMove("A RIGHT -1").isEmpty());
        assertTrue(underTest.parseMove("A RIGHT abc").isEmpty());
    }
}
