package hu.nye.progtech.rushhour;

import hu.nye.progtech.rushhour.service.Game;

/**
 * Az alkalmazas belepesi pontja.
 */
public class Main {
    public static void main(String[] args) {
        Game game = new Game();
        game.start();
    }
}
