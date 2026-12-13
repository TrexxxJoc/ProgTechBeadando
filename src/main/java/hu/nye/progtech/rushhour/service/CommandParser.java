package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.MoveCommand;

/**
 * Parancssori bemenet feldolgozasa.
 */
public class CommandParser {

    public MoveCommand parseMove(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Ures parancs!");
        }
        String[] parts = input.trim().split("\s+");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Hibas formatum! Helyes: <JARMU> <IRANY> <LEPESSZAM> (pl. A RIGHT 2)");
        }
        if (parts[0].length() != 1 || !Character.isLetter(parts[0].charAt(0))) {
            throw new IllegalArgumentException("A jarmu azonositoja egyetlen betu kell legyen!");
        }
        char vehicleId = Character.toUpperCase(parts[0].charAt(0));

        Direction direction;
        try {
            direction = Direction.valueOf(parts[1].toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Ervenytelen irany! Hasznald: UP, DOWN, LEFT, RIGHT");
        }

        int steps;
        try {
            steps = Integer.parseInt(parts[2]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("A lepesszamnak egesz szamnak kell lennie!");
        }
        return new MoveCommand(vehicleId, direction, steps);
    }
}
