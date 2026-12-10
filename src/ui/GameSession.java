package ui;

import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import gameClasses.chessClock;
import gameClasses.game;
import gameClasses.player;

// Everything that belongs to one game's windows, rather than to a single window:
//     The pause menu (the Pause button or the Esc key in any game window).
//     The game over menu, which pops up once when the game ends instead of closing the windows.
//     The chess clock, which counts down for whoever's turn it is and shows both times in every status bar.
//     Going back to the start menu or quitting from either menu.
// GameLauncher makes one of these for each game and adds every game window to it.
public class GameSession {

    // How often the chess clock is updated, in milliseconds.
    private static final int CLOCK_UPDATE_DELAY = 100;

    // Players with less time than this, in milliseconds, have their time shown in red.
    private static final long LOW_TIME = 30 * 1000;

    private game currentGame;

    // The person playing against the computer, or null in two player mode.
    // Used to say "You win!" or "You lose!" instead of naming the winning color.
    private player humanPlayer;

    // Boards are covered between turns (two player Fog of War or hidden effects), or null.
    // The clock does not run while the player whose turn it is cannot see their board.
    private FogTurnHandoff handoff;

    // What to run to show the start menu again (passed to GameLauncher.startGame by Main).
    private Runnable returnToMenuAction;

    private ArrayList<JFrame> windows = new ArrayList<JFrame>();
    private ArrayList<StatusPanel> statusPanels = new ArrayList<StatusPanel>();

    private Timer clockTimer; // null when the game is not timed
    private long lastClockUpdate; // when the clock was last updated, from System.nanoTime

    private boolean gameOverMenuShown = false;

    public GameSession(game currentGame, player humanPlayer, FogTurnHandoff handoff, Runnable returnToMenuAction) {
        this.currentGame = currentGame;
        this.humanPlayer = humanPlayer;
        this.handoff = handoff;
        this.returnToMenuAction = returnToMenuAction;
    }

    // Adds a game window. Its Pause button and the Esc key open the pause menu.
    public void addWindow(JFrame window, StatusPanel statusPanel) {
        windows.add(window);
        statusPanels.add(statusPanel);

        statusPanel.setPauseAction(() -> openPauseMenu(window));

        // Esc works anywhere in the window, not only when the board has the keyboard focus.
        JComponent windowContents = window.getRootPane();
        windowContents.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "pause");
        windowContents.getActionMap().put("pause", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {openPauseMenu(window);}
        });
    }

    // Starts the clock (in timed games) and watches for the game ending. Called once every window has been added.
    public void start() {
        currentGame.addChangeListener(this::checkForGameOver);

        if (currentGame.getClock() != null) {
            lastClockUpdate = System.nanoTime();
            clockTimer = new Timer(CLOCK_UPDATE_DELAY, e -> updateClock());
            clockTimer.start();
        }

        showClockTimes();
    }

    // Takes the time since the last update off the clock of the player whose turn it is, then shows both times.
    private void updateClock() {
        long now = System.nanoTime();
        long millisecondsPassed = (now - lastClockUpdate) / 1000000;
        lastClockUpdate = now;

        // When the boards take turns being covered, the clock waits until the player has uncovered their board.
        boolean playerCanSeeBoard = handoff == null || handoff.isRevealedTo(currentGame.getCurrentPlayer());

        if (playerCanSeeBoard) {
            currentGame.tickClock(millisecondsPassed);
        }

        showClockTimes();

        if (currentGame.isOver()) {
            clockTimer.stop();
        }
    }

    // Shows both players' time left in every status bar, e.g. "White 4:59 | Black 5:00".
    // The player whose turn it is is shown in bold, and anyone low on time is shown in red.
    private void showClockTimes() {
        chessClock clock = currentGame.getClock();

        if (clock == null) {
            return;
        }

        String clockText = "<html>" + getClockPart(clock, true) + " &nbsp;|&nbsp; " + getClockPart(clock, false) + "</html>";

        for (StatusPanel statusPanel : statusPanels) {
            statusPanel.setClockText(clockText);
        }
    }

    // Returns one player's part of the clock text, e.g. "White 4:59", using Swing's simple HTML for bold and red.
    private String getClockPart(chessClock clock, boolean forWhite) {
        long timeLeft = clock.getTimeLeft(forWhite);

        String text = "White ";
        if (forWhite == false) {
            text = "Black ";
        }

        text += chessClock.formatTime(timeLeft);

        if (timeLeft < LOW_TIME) {
            text = "<font color='red'>" + text + "</font>";
        }

        if (currentGame.isOver() == false && currentGame.getCurrentPlayer().controlsWhite() == forWhite) {
            text = "<b>" + text + "</b>";
        }

        return text;
    }

    // Pauses the game and shows the pause menu over the passed window.
    // Once the game is over, the game over menu is shown instead, since there is nothing to pause.
    private void openPauseMenu(Window window) {
        if (currentGame.isOver()) {
            showGameOverMenu();
            return;
        }

        currentGame.setPaused(true);

        GameMenuDialog pauseMenu = new GameMenuDialog(window, "Paused", "The clock is stopped until you resume");
        pauseMenu.addButton("Resume", this::resume);
        pauseMenu.addButton("Main Menu", this::returnToMenu);
        pauseMenu.addButton("Quit Game", this::quitGame);
        pauseMenu.setCloseAction(this::resume);
        pauseMenu.showMenu();
    }

    // Unpauses the game. The clock restarts from now, so the time spent paused is not counted.
    private void resume() {
        lastClockUpdate = System.nanoTime();
        currentGame.setPaused(false);
    }

    // Shows the game over menu the first time the game is seen to be over.
    // It is shown a moment later (invokeLater), so every window finishes redrawing the final board first.
    private void checkForGameOver() {
        if (currentGame.isOver() && gameOverMenuShown == false) {
            gameOverMenuShown = true;
            showClockTimes();
            SwingUtilities.invokeLater(this::showGameOverMenu);
        }
    }

    // Shows who won and lets the players go back to the menu or quit. The windows stay open behind it.
    // Closing it with the X leaves the final board on screen. The Pause button (or Esc) brings it back.
    private void showGameOverMenu() {
        // In two player mode the menu goes in the middle of the screen, between the two windows.
        Window menuOwner = null;
        if (windows.size() == 1) {
            menuOwner = windows.get(0);
        }

        GameMenuDialog gameOverMenu = new GameMenuDialog(menuOwner, getResultTitle(), currentGame.getStatusMessage());
        gameOverMenu.addButton("Main Menu", this::returnToMenu);
        gameOverMenu.addButton("Quit Game", this::quitGame);
        gameOverMenu.showMenu();
    }

    // Returns the big title for the game over menu.
    //     vs Computer: "You win!" or "You lose!"
    //     Two Player: "White wins!" or "Black wins!"
    //     A draw: "Draw!"
    private String getResultTitle() {
        player winner = currentGame.getWinner();

        if (winner == null) {
            return "Draw!";
        }

        if (humanPlayer != null) {
            if (winner == humanPlayer) {return "You win!";}
            return "You lose!";
        }

        return currentGame.getColorName(winner) + " wins!";
    }

    // Closes every game window and shows the start menu again.
    // The game is left paused so the computer never moves on a closed board.
    private void returnToMenu() {
        currentGame.setPaused(true);

        if (clockTimer != null) {
            clockTimer.stop();
        }

        for (JFrame window : windows) {
            window.dispose();
        }

        if (returnToMenuAction != null) {
            returnToMenuAction.run();
        }
    }

    // Closes the program.
    private void quitGame() {
        System.exit(0);
    }
}
