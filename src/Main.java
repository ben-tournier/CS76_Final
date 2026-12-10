import javax.swing.SwingUtilities;

import ui.GameLauncher;
import ui.GameOptions;
import ui.StartMenuFrame;
import gameClasses.*;

// Entry point: starts the program.
public class Main {

    public static void main(String[] args) {
        // Swing UI should be created on the Event Dispatch Thread.
        // The start menu shows first; clicking "Play Classic" calls startClassicGame().
        SwingUtilities.invokeLater(Main::showStartMenu);
    }

    // Opens the start menu. Runs when the program starts and again after each game ends,
    // so the user can pick another game mode.
    private static void showStartMenu() {
        StartMenuFrame menu = new StartMenuFrame(Main::startClassicGame, Main::startCustomGame, Main::startFogOfWarGame);
        menu.setVisible(true);
    }

    // Classic mode always uses the standard 8x8 board.
    private static void startClassicGame(GameOptions options) {
        startGame(8, options, false, boardSetup.PieceAmount.NORMAL);
    }

    // Custom board mode uses the size and piece amount the user picked in the menu.
    private static void startCustomGame(int boardSize, GameOptions options) {
        startGame(boardSize, options, false, options.getPieceAmount());
    }

    // Fog of War mode: a standard 8x8 board where each player only sees what their pieces can move to.
    private static void startFogOfWarGame(GameOptions options) {
        startGame(8, options, true, boardSetup.PieceAmount.NORMAL);
    }

    // Sets up a board of the passed size and the players, then opens the chess board window.
    // Used by classic mode (size 8), Fog of War (size 8) and the custom board mode (size chosen by the user).
    // The options hold the mode and color picked on the options screen. fogOfWar turns on Fog of War mode.
    // pieceAmount decides how many pieces each player starts with.
    private static void startGame(int boardSize, GameOptions options, boolean fogOfWar, boardSetup.PieceAmount pieceAmount) {
        board gameBoard = new board(boardSize);
        player player1 = new player(true);
        player player2 = new player(false);

        player1.connectOpponent(player2);
        player2.connectOpponent(player1);

        // Places both armies. The number and type of pieces scale with the board size and the
        // amount picked (see boardSetup). Normal on an 8x8 board is the standard starting position.
        boardSetup.setUpPieces(gameBoard, player1, player2, pieceAmount);
        // Opens the board windows for the mode picked on the options screen.
        // When the game ends, its windows close and the start menu opens again.
        GameLauncher.startGame(gameBoard, player1, player2, options, fogOfWar, Main::showStartMenu);
    }
}
