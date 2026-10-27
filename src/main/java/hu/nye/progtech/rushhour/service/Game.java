package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.ui.BoardRenderer;
import java.io.PrintStream;
import java.util.Optional;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A játék életciklusát és a parancssoros interakciókat vezérlő osztály.
 * A követelményeknek megfelelően a játékmenet a start() metódusban fut.
 */
public class Game {

    private static final Logger LOGGER = LoggerFactory.getLogger(Game.class);

    private final BoardService boardService;
    private final CommandParser commandParser;
    private final BoardRenderer boardRenderer;
    private final Scanner scanner;
    private final PrintStream out;

    public Game(BoardService boardService,
                CommandParser commandParser,
                BoardRenderer boardRenderer,
                Scanner scanner,
                PrintStream out) {
        this.boardService = boardService;
        this.commandParser = commandParser;
        this.boardRenderer = boardRenderer;
        this.scanner = scanner;
        this.out = out;
    }

    /**
     * Elindítja a parancssoros játékot.
     */
    public void start() {
        LOGGER.info("Rush Hour jatek inditasa...");
        out.println("=== RUSH HOUR NxM PARANCSSOROS JATEK ===");
        out.print("Kerem adja meg a jatekos nevet: ");
        String playerName = scanner.hasNextLine() ? scanner.nextLine().trim() : "Jatekos";
        if (playerName.isEmpty()) {
            playerName = "Jatekos";
        }
        out.println("Udvozoljuk, " + playerName + "! On az 'A' jelu celjarmuvet iranyitja.");

        Board board = boardService.createDefaultBoard();

        boolean running = true;
        while (running) {
            out.println();
            out.print(boardRenderer.render(board));
            out.println("Irjon be egy lepest (pl. 'A RIGHT 2', 'C DOWN 1') vagy 'exit' a kilepeshez:");
            out.print("> ");

            if (!scanner.hasNextLine()) {
                break;
            }
            String line = scanner.nextLine().trim();
            if ("exit".equalsIgnoreCase(line) || "quit".equalsIgnoreCase(line)) {
                out.println("Jatek befejezve. Viszlat, " + playerName + "!");
                running = false;
                continue;
            }

            Optional<Move> moveOpt = commandParser.parseMove(line);
            if (moveOpt.isEmpty()) {
                out.println("Hibas parancs formatum! Hasznalat: <JarmuBetu> <UP|DOWN|LEFT|RIGHT> <Lepesszam>");
                continue;
            }

            boolean applied = boardService.applyMove(board, moveOpt.get());
            if (!applied) {
                out.println("Ervenytelen lepes! A valasztott irany nem megfelelo, vagy utban van egy masik jarmu/fal.");
                continue;
            }

            if (boardService.isHumanWinner(board)) {
                out.println();
                out.print(boardRenderer.render(board));
                out.println("Gratulalunk, " + playerName + "! Kijutott az 'A' jarmuvel, megnyerte a jatekot!");
                running = false;
            }
            // TODO (2. merfoldko): Gepi ellenfel (AI) korok, fajlbol betoltes/mentes es JDBC High Score
        }
    }
}
