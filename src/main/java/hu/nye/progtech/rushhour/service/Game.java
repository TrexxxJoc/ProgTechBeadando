package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.MoveCommand;
import hu.nye.progtech.rushhour.persistence.BoardFileRepository;
import hu.nye.progtech.rushhour.persistence.HighScoreRepository;
import hu.nye.progtech.rushhour.ui.BoardRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;
import java.util.Scanner;

/**
 * A jatekmenetet vezerlo fo osztaly (Controller).
 */
public class Game {
    private static final Logger LOGGER = LoggerFactory.getLogger(Game.class);

    private final BoardService boardService;
    private final AiPlayerService aiPlayerService;
    private final CommandParser commandParser;
    private final BoardRenderer boardRenderer;
    private final BoardFileRepository fileRepository;
    private final HighScoreRepository highScoreRepository;

    public Game() {
        this.boardService = new BoardService();
        this.aiPlayerService = new AiPlayerService(boardService);
        this.commandParser = new CommandParser();
        this.boardRenderer = new BoardRenderer();
        this.fileRepository = new BoardFileRepository();
        this.highScoreRepository = new HighScoreRepository();
    }

    public void start() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== RUSH HOUR (NxM) - KETSZEMELYES STRATEGIAI JATEK ===");
        System.out.print("Add meg a neved: ");
        String playerName = scanner.nextLine().trim();
        if (playerName.isEmpty()) {
            playerName = "Jatekos";
        }
        LOGGER.info("Jatek inditasa: {}", playerName);

        Board board = fileRepository.loadFromFile("board.txt");
        printHelp();

        boolean running = true;
        while (running) {
            System.out.println(boardRenderer.render(board));

            if (boardService.hasHumanWon(board)) {
                System.out.println("GRATULALOK " + playerName + "! Kivezetted az 'A' celjarmuvet, NYERTEL!");
                highScoreRepository.recordWin(playerName);
                printHighScores();
                break;
            }
            if (boardService.hasAiWon(board)) {
                System.out.println("A GEPI AI NYERT! Sikeresen kivezette a 'B' celjarmuvet.");
                highScoreRepository.recordWin("Gepi AI");
                printHighScores();
                break;
            }

            System.out.print(playerName + " lepese (pl. A RIGHT 2 | save <fajl> | load <fajl> | scores | exit): ");
            String line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("exit")) {
                System.out.println("Kilepes a jatekbol.");
                running = false;
            } else if (line.equalsIgnoreCase("help")) {
                printHelp();
            } else if (line.equalsIgnoreCase("scores")) {
                printHighScores();
            } else if (line.toLowerCase().startsWith("save ")) {
                String path = line.substring(5).trim();
                try {
                    fileRepository.saveToFile(board, path);
                    System.out.println("Allas elmentve ide: " + path);
                } catch (IOException e) {
                    System.out.println("Hiba a mentes soran: " + e.getMessage());
                }
            } else if (line.toLowerCase().startsWith("load ")) {
                String path = line.substring(5).trim();
                board = fileRepository.loadFromFile(path);
                System.out.println("Palya betoltve: " + path);
            } else {
                try {
                    MoveCommand humanMove = commandParser.parseMove(line);
                    board = boardService.applyMove(board, humanMove);
                    LOGGER.info("Human lepes: {}", humanMove);

                    if (boardService.hasHumanWon(board)) {
                        System.out.println(boardRenderer.render(board));
                        System.out.println("GRATULALOK " + playerName + "! NYERTEL!");
                        highScoreRepository.recordWin(playerName);
                        printHighScores();
                        break;
                    }

                    MoveCommand aiMove = aiPlayerService.chooseMove(board);
                    if (aiMove != null) {
                        board = boardService.applyMove(board, aiMove);
                        System.out.println("Gepi AI lepese: " + aiMove);
                        LOGGER.info("AI lepes: {}", aiMove);
                    } else {
                        System.out.println("A gepi AI nem tud lepni!");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Hiba: " + e.getMessage());
                }
            }
        }
    }

    private void printHelp() {
        System.out.println("Celod: vezesd ki az 'A' jarmuvet a jobb oldali kijaraton (>).");
        System.out.println("A gepi AI celja: kivezetni a 'B' jarmuvet a bal oldali kijaraton (<).");
        System.out.println("Parancsok: <BETU> <UP|DOWN|LEFT|RIGHT> <LEPESSZAM>, save <fajl>, load <fajl>, scores, exit");
    }

    private void printHighScores() {
        System.out.println("--- HIGH SCORE TABLAZAT ---");
        Map<String, Integer> scores = highScoreRepository.getTopScores();
        if (scores.isEmpty()) {
            System.out.println("Meg nincs rogzitett gyozelem.");
        } else {
            scores.forEach((name, wins) -> System.out.println(name + ": " + wins + " gyozelem"));
        }
        System.out.println("---------------------------");
    }
}
