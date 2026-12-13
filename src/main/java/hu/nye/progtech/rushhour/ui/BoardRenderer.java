package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;

/**
 * A jatektabla konzolos megjeleniteseert felelos View osztaly.
 */
public class BoardRenderer {

    public String render(Board board) {
        int rows = board.getRows();
        int cols = board.getCols();
        char[][] grid = new char[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = '.';
            }
        }

        for (Vehicle v : board.getVehicles().values()) {
            for (Position pos : v.getOccupiedPositions()) {
                grid[pos.getRow()][pos.getCol()] = v.getId();
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("    ");
        for (int c = 0; c < cols; c++) {
            sb.append((char) ('a' + c)).append(' ');
        }
        sb.append(System.lineSeparator());
        sb.append("   +").append("--".repeat(cols)).append("+").append(System.lineSeparator());

        for (int r = 0; r < rows; r++) {
            String leftMarker = (board.getAiExit().getRow() == r && board.getAiExit().getCol() == 0) ? "<" : " ";
            sb.append(String.format("%2d%s|", r + 1, leftMarker));
            for (int c = 0; c < cols; c++) {
                sb.append(grid[r][c]).append(' ');
            }
            String rightMarker = (board.getHumanExit().getRow() == r && board.getHumanExit().getCol() == cols - 1)
                    ? "> [A EXIT]"
                    : "";
            sb.append("|").append(rightMarker);
            if (board.getAiExit().getRow() == r && board.getAiExit().getCol() == 0) {
                sb.append(" [B EXIT balra]");
            }
            sb.append(System.lineSeparator());
        }
        sb.append("   +").append("--".repeat(cols)).append("+").append(System.lineSeparator());
        return sb.toString();
    }
}
