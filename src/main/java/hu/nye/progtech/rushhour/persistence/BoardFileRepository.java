package hu.nye.progtech.rushhour.persistence;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Palya betoltese es mentese szovegfajlbol (txt).
 */
public class BoardFileRepository {
    private static final Logger LOGGER = LoggerFactory.getLogger(BoardFileRepository.class);

    public Board loadFromFile(String filePath) {
        File file = new File(filePath);
        if (file.exists() && file.isFile()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
                return parseBoard(reader);
            } catch (Exception e) {
                LOGGER.warn("Hiba a fajl olvasasakor ({}), alapertelmezett palya betoltese...", filePath, e);
            }
        }
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("board.txt")) {
            if (is != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                    return parseBoard(reader);
                }
            }
        } catch (Exception e) {
            LOGGER.warn("Alapertelmezett resource palya hiba, ures palya indul.", e);
        }
        return createDefaultEmptyBoard();
    }

    public void saveToFile(Board board, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, StandardCharsets.UTF_8))) {
            writer.write(board.getRows() + " " + board.getCols());
            writer.newLine();
            writer.write(board.getHumanExit().getRow() + " " + board.getHumanExit().getCol());
            writer.newLine();
            writer.write(board.getAiExit().getRow() + " " + board.getAiExit().getCol());
            writer.newLine();
            for (Vehicle v : board.getVehicles().values()) {
                writer.write(v.toString());
                writer.newLine();
            }
        }
        LOGGER.info("Palya sikeresen elmentve: {}", filePath);
    }

    public Board createDefaultEmptyBoard() {
        Map<Character, Vehicle> vehicles = new LinkedHashMap<>();
        vehicles.put('A', new Vehicle('A', new Position(2, 1), 2, Orientation.HORIZONTAL));
        vehicles.put('B', new Vehicle('B', new Position(3, 8), 2, Orientation.HORIZONTAL));
        return new Board(6, 12, new Position(2, 11), new Position(3, 0), vehicles);
    }

    private Board parseBoard(BufferedReader reader) throws IOException {
        String dimLine = reader.readLine();
        if (dimLine == null) {
            return createDefaultEmptyBoard();
        }
        String[] dims = dimLine.trim().split("\s+");
        int rows = Integer.parseInt(dims[0]);
        int cols = Integer.parseInt(dims[1]);

        String[] hExitParts = reader.readLine().trim().split("\s+");
        Position humanExit = new Position(Integer.parseInt(hExitParts[0]), Integer.parseInt(hExitParts[1]));

        String[] aiExitParts = reader.readLine().trim().split("\s+");
        Position aiExit = new Position(Integer.parseInt(aiExitParts[0]), Integer.parseInt(aiExitParts[1]));

        Map<Character, Vehicle> vehicles = new LinkedHashMap<>();
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split("\s+");
            char id = parts[0].charAt(0);
            int r = Integer.parseInt(parts[1]);
            int c = Integer.parseInt(parts[2]);
            int len = Integer.parseInt(parts[3]);
            Orientation orientation = Orientation.valueOf(parts[4].toUpperCase());
            vehicles.put(id, new Vehicle(id, new Position(r, c), len, orientation));
        }
        return new Board(rows, cols, humanExit, aiExit, vehicles);
    }
}
