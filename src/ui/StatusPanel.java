package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Bar under the board showing whose turn it is and the latest message.
 * <p>
 * The right side holds the chess clock (only shown in timed games) and the
 * Pause button (only shown once a pause action is given).
 */
public class StatusPanel extends JPanel {

    private final JLabel turnLabel;    // e.g. "White's turn"
    private final JLabel messageLabel; // most recent message, e.g. "Selected e2"
    private final JLabel clockLabel;   // both players' time left, e.g. "White 4:59 | Black 5:00"
    private final JButton pauseButton; // opens the pause menu

    private Runnable pauseAction; // what the Pause button does, or null before one is given

    /**
     * Creates the status bar. White moves first, so it starts on White's turn
     * with no message. The clock and Pause button start hidden.
     */
    public StatusPanel() {
        setLayout(new BorderLayout());

        turnLabel = new JLabel("White's turn");
        messageLabel = new JLabel("");

        JPanel leftSide = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftSide.setOpaque(false);
        leftSide.add(turnLabel);
        leftSide.add(new JLabel(" | ")); // separator between the turn and the message
        leftSide.add(messageLabel);

        clockLabel = new JLabel("");
        clockLabel.setVisible(false);

        pauseButton = new JButton("Pause");
        pauseButton.setFocusPainted(false);
        pauseButton.setToolTipText("Open the pause menu (Esc)");
        pauseButton.setVisible(false);
        pauseButton.addActionListener(e -> {
            if (pauseAction != null) {
                pauseAction.run();
            }
        });

        JPanel rightSide = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightSide.setOpaque(false);
        rightSide.add(clockLabel);
        rightSide.add(pauseButton);

        add(leftSide, BorderLayout.CENTER);
        add(rightSide, BorderLayout.EAST);
    }

    /**
     * Updates the turn display.
     *
     * @param color the player whose turn it is, e.g. "White" or "Black"
     */
    public void setTurn(String color) {
        turnLabel.setText(color + "'s turn");
    }

    /**
     * Replaces the current message with a new one.
     *
     * @param message the text to show
     */
    public void showMessage(String message) {
        messageLabel.setText(message);
    }

    /**
     * Shows the chess clock with the passed text, or hides it.
     *
     * @param clockText the text to show (Swing's simple HTML works), or null to hide the clock
     */
    public void setClockText(String clockText) {
        clockLabel.setText(clockText);
        clockLabel.setVisible(clockText != null);
    }

    /**
     * Shows the Pause button and sets what it does when clicked.
     *
     * @param action what to run when Pause is clicked (e.g. open the pause menu)
     */
    public void setPauseAction(Runnable action) {
        pauseAction = action;
        pauseButton.setVisible(true);
    }
}
