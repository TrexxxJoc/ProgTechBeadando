package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import java.util.Optional;

/**
 * A parancssorról beérkező szöveges lépések (pl. "A RIGHT 2" vagy "C DOWN 1")
 * feldolgozásáért felelős osztály.
 */
public class CommandParser {

    /**
     * Szöveges bemenetből Move objektumot állít elő, ha a formátum helyes.
     * Várt formátum: "<JárműID> <IRÁNY> <LÉPÉSSZÁM>" (pl. "A RIGHT 2" vagy "A J 2").
     */
    public Optional<Move> parseMove(String input) {
        if (input == null || input.trim().isEmpty()) {
            return Optional.empty();
        }
        String[] parts = input.trim().split("\\s+");
        if (parts.length != 3 || parts[0].length() != 1) {
            return Optional.empty();
        }

        char vehicleId = Character.toUpperCase(parts[0].charAt(0));
        Optional<Direction> directionOpt = parseDirection(parts[1]);
        if (directionOpt.isEmpty()) {
            return Optional.empty();
        }

        try {
            int steps = Integer.parseInt(parts[2]);
            if (steps <= 0) {
                return Optional.empty();
            }
            return Optional.of(new Move(vehicleId, directionOpt.get(), steps));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private Optional<Direction> parseDirection(String rawDir) {
        String upper = rawDir.toUpperCase();
        switch (upper) {
            case "UP":
            case "U":
            case "FEL":
            case "F":
                return Optional.of(Direction.UP);
            case "DOWN":
            case "D":
            case "LE":
                return Optional.of(Direction.DOWN);
            case "LEFT":
            case "L":
            case "BAL":
            case "B":
                return Optional.of(Direction.LEFT);
            case "RIGHT":
            case "R":
            case "JOBB":
            case "J":
                return Optional.of(Direction.RIGHT);
            default:
                return Optional.empty();
        }
    }
}
