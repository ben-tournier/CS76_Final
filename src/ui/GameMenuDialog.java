package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

// A small menu that pops up over the game, used for the pause menu and the game over menu.
// It has a title, a line of detail, and a row of buttons, e.g. "Paused" with Resume, Main Menu and Quit Game.
// While it is open the game windows cannot be clicked, so nobody can move until a button is picked.
public class GameMenuDialog extends JDialog {

    // Colors match the start menu so the menu fits the look of the game.
    private static final Color MENU_BACKGROUND = new Color(60, 45, 35);
    private static final Color MENU_TEXT = new Color(240, 217, 181);

    private JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
    private Runnable closeAction; // what closing the menu with the window's X does, or null to just close it

    // owner is the game window the menu is shown over, or null to show it in the middle of the screen.
    public GameMenuDialog(Window owner, String title, String detail) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setResizable(false);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(MENU_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MENU_TEXT, 2),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        titleLabel.setForeground(MENU_TEXT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4)); // a little room so the last letter is never cut off
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel detailLabel = new JLabel(detail);
        detailLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        detailLabel.setForeground(MENU_TEXT);
        detailLabel.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4)); // same room as the title
        detailLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(detailLabel);
        card.add(Box.createVerticalStrut(20));
        card.add(buttonRow);

        add(card);

        // Closing the menu with the window's X runs the close action (e.g. Resume for the pause menu).
        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                dispose();

                if (closeAction != null) {
                    closeAction.run();
                }
            }
        });
    }

    // Adds a button to the row. Clicking it closes the menu and then runs the action.
    public void addButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        button.setBackground(MENU_TEXT);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(140, 40));
        button.addActionListener(e -> {
            dispose();
            action.run();
        });

        buttonRow.add(button);
    }

    // Sets what closing the menu with the window's X does.
    public void setCloseAction(Runnable action) {closeAction = action;}

    // Shows the menu in the middle of its owner (or the screen). Waits here until the menu is closed.
    public void showMenu() {
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }
}
