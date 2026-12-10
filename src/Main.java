import java.util.ArrayList;

import javax.swing.SwingUtilities;

import ui.GameLauncher;
import ui.GameOptions;
import ui.StartMenuFrame;
import gameClasses.*;
import gameClasses.pieces.*;
import gameClasses.effects.effectList;
import gameClasses.effects.pieceEffect;

// Entry point: starts the program.
public class Main {

    // The choices made on the options screen. Kept for the whole program, so they stay picked after going back to the menu.
    private static GameOptions options = new GameOptions();

    public static void main(String[] args) {
        // Swing UI should be created on the Event Dispatch Thread.
        // The start menu shows first; clicking "Play Classic" calls startClassicGame().
        SwingUtilities.invokeLater(Main::showStartMenu);
    }

    // Opens the start menu. Runs when the program starts and again when Main Menu is picked on the pause or
    // game over menu, so the user can pick another game mode.
    private static void showStartMenu() {
        StartMenuFrame menu = new StartMenuFrame(Main::startClassicGame, Main::startCustomGame, Main::startFogOfWarGame,
                Main::startEffectsGame, options);
        menu.setVisible(true);
    }

    // Classic mode always uses the standard 8x8 board.
    private static void startClassicGame(GameOptions options) {
        startGame(8, options, false, boardSetup.PieceAmount.NORMAL, false);
    }

    // Custom board mode uses the size and piece amount the user picked in the menu.
    private static void startCustomGame(int boardSize, GameOptions options) {
        startGame(boardSize, options, false, options.getPieceAmount(), false);
    }

    // Fog of War mode: a standard 8x8 board where each player only sees what their pieces can move to.
    private static void startFogOfWarGame(GameOptions options) {
        startGame(8, options, true, boardSetup.PieceAmount.NORMAL, false);
    }

    // Random Effects mode: a standard 8x8 board where both sides get the same random effects on random pieces.
    private static void startEffectsGame(GameOptions options) {
        startGame(8, options, false, boardSetup.PieceAmount.NORMAL, true);
    }

    // Sets up a board of the passed size and the players, then opens the chess board window.
    // Used by classic mode (size 8), Fog of War (size 8) and the custom board mode (size chosen by the user).
    // The options hold the mode and color picked on the options screen. fogOfWar turns on Fog of War mode.
    // pieceAmount decides how many pieces each player starts with.
    // withEffects picks the effects for a Random Effects game, which GameLauncher then hands out.
    private static void startGame(int boardSize, GameOptions options, boolean fogOfWar, boardSetup.PieceAmount pieceAmount, boolean withEffects) {
        board gameBoard = new board(boardSize);
        player player1 = new player(true);
        player player2 = new player(false);

        player1.connectOpponent(player2);
        player2.connectOpponent(player1);

        // Places both armies. The number and type of pieces scale with the board size and the
        // amount picked (see boardSetup). Normal on an 8x8 board is the standard starting position.
        boardSetup.setUpPieces(gameBoard, player1, player2, pieceAmount);

        // The effects both players get this game. Empty if this is not a Random Effects game.
        ArrayList<pieceEffect> pickedEffects = new ArrayList<pieceEffect>();

        if (withEffects) {
            pickedEffects = effectList.getEffectsFromCounts(options.getEffectCounts());
        }

        // Opens the board windows for the mode picked on the options screen.
        // The Main Menu button on the pause and game over menus opens the start menu again.
        GameLauncher.startGame(gameBoard, player1, player2, options, fogOfWar, pickedEffects, Main::showStartMenu);
    }
}
