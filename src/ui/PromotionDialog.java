package ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import gameClasses.board;
import gameClasses.pieces.piece;

// The window that asks which piece a pawn should promote into.
// Styled like the start menu: dark wood background, a serif title,
// and a row of tiles colored like board squares, each showing a piece's picture.
public class PromotionDialog {

    private static final String[] CHOICES = {"queen", "rook", "bishop", "knight"};
    private static final int ICON_SIZE = 60;

    // The piece the player clicked, or null if they closed the window.
    private String pickedChoice = null;

    private PromotionDialog() {}

    // Opens the window and waits for the player to pick.
    // Returns "queen", "rook", "bishop" or "knight", or null if the window was closed.
    public static String ask(Component parent, boolean pieceIsWhite) {
        PromotionDialog promotion = new PromotionDialog();
        promotion.show(parent, pieceIsWhite);
        return promotion.pickedChoice;
    }

    private void show(Component parent, boolean pieceIsWhite) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);

        // Modal, so the board can not be clicked until a piece is picked.
        JDialog dialog = new JDialog(owner, "Pawn Promotion", JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        JPanel screen = new JPanel(new BorderLayout(0, 16));
        screen.setBackground(StartMenuPanel.BACKGROUND);
        screen.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        JLabel title = new JLabel("Promote Your Pawn", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 30));
        title.setForeground(StartMenuPanel.LIGHT);
        screen.add(title, BorderLayout.NORTH);

        // The gaps show the background between tiles, like the start menu grid.
        JPanel tiles = new JPanel(new GridLayout(1, CHOICES.length, 8, 8));
        tiles.setOpaque(false);

        for (int choiceIndex = 0; choiceIndex < CHOICES.length; choiceIndex++) {
            String choice = CHOICES[choiceIndex];
            JButton tile = createTile(choice, pieceIsWhite);

            // Alternating light and dark like a board.
            tile.setBackground(choiceIndex % 2 == 0 ? StartMenuPanel.LIGHT : StartMenuPanel.DARK);

            tile.addActionListener(e -> {
                pickedChoice = choice;
                dialog.dispose();
            });

            tiles.add(tile);
        }

        screen.add(tiles, BorderLayout.CENTER);

        dialog.setContentPane(screen);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true); // blocks here until the window is closed
    }

    // Makes one tile showing the piece's picture with its name underneath.
    private JButton createTile(String choice, boolean pieceIsWhite) {
        piece examplePiece = board.createPromotionPiece(choice, pieceIsWhite, 1, 1);
        String name = Character.toUpperCase(choice.charAt(0)) + choice.substring(1);

        JButton tile = new JButton(name, examplePiece.getPieceIcon(ICON_SIZE));
        tile.setFont(new Font("Dialog", Font.BOLD, 16));
        tile.setVerticalTextPosition(SwingConstants.BOTTOM);
        tile.setHorizontalTextPosition(SwingConstants.CENTER);
        tile.setFocusPainted(false);
        tile.setBorderPainted(false);
        tile.setOpaque(true);
        tile.setPreferredSize(new Dimension(110, 120));

        return tile;
    }
}
