package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;

/**
 * A játéktábla szöveges (konzolos) megjelenítéséért felelős osztály.
 */
public class BoardRenderer {

    /**
     * Karakterlánc (String) formájában kirajzolja az NxM-es táblát oszlopbetűkkel (a..l)
     * és sorszámokkal (1..N).
     */
    public String render(Board board) {
        char[][] grid = new char[board.getRows()][board.getCols()];
        for (int r = 0; r < board.getRows(); r++) {
            for (int c = 0; c < board.getCols(); c++) {
                grid[r][c] = '.';
            }
        }

        for (Vehicle vehicle : board.getVehicles()) {
            for (Position pos : vehicle.getOccupiedPositions()) {
                if (board.isInside(pos)) {
                    grid[pos.getRow()][pos.getCol()] = vehicle.getId();
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("    ");
        for (int c = 0; c < board.getCols(); c++) {
            sb.append((char) ('a' + c)).append(' ');
        }
        sb.append(System.lineSeparator());

        for (int r = 0; r < board.getRows(); r++) {
            sb.append(String.format("%2d |", r + 1));
            for (int c = 0; c < board.getCols(); c++) {
                sb.append(grid[r][c]).append(' ');
            }
            sb.append('|');
            if (board.getHumanExit().getRow() == r) {
                sb.append(" -> [A KIJARAT]");
            }
            if (board.getAiExit().getRow() == r) {
                sb.append(" -> [B KIJARAT]");
            }
            sb.append(System.lineSeparator());
        }
        return sb.toString();
    }
}
