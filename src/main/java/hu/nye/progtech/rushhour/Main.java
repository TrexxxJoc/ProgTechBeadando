package hu.nye.progtech.rushhour;

import hu.nye.progtech.rushhour.service.BoardService;
import hu.nye.progtech.rushhour.service.CommandParser;
import hu.nye.progtech.rushhour.service.Game;
import hu.nye.progtech.rushhour.ui.BoardRenderer;
import java.util.Scanner;

/**
 * Az alkalmazás belépési pontja.
 */
public class Main {

    public static void main(String[] args) {
        BoardService boardService = new BoardService();
        CommandParser commandParser = new CommandParser();
        BoardRenderer boardRenderer = new BoardRenderer();
        Scanner scanner = new Scanner(System.in);

        Game game = new Game(boardService, commandParser, boardRenderer, scanner, System.out);
        game.start();
    }
}
