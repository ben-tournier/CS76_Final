package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;

import javax.swing.JComponent;

// The name of the effect being placed, drawn just under the mouse while a player chooses pieces for their effects.
// It is put over the whole window (as the window's glass pane) so it can follow the mouse across the board.
// It has no mouse listeners, so clicks go straight through it to the squares underneath.
public class EffectCursorLabel extends JComponent {

    // Colors match the start menu so the label fits the look of the game.
    private static final Color LABEL_BACKGROUND = new Color(60, 45, 35);
    private static final Color LABEL_TEXT = new Color(240, 217, 181);

    // How far under the mouse the label is drawn, in pixels, so it does not cover the piece being pointed at too much.
    private static final int DISTANCE_BELOW_MOUSE = 22;

    private String text; // null when there is nothing to show
    private Point mousePoint; // null when the mouse is not over the board

    public EffectCursorLabel() {
        setOpaque(false);
        setFont(new Font("SansSerif", Font.BOLD, 14));
    }

    // Sets the text to show, or null to show nothing.
    public void setText(String newText) {
        text = newText;
        repaint();
    }

    // Moves the label to follow the mouse. The point uses this label's position on screen (see SwingUtilities.convertPoint).
    // Passing null hides the label until the mouse comes back.
    public void setMousePoint(Point newMousePoint) {
        mousePoint = newMousePoint;
        repaint();
    }

    // Draws the text in a small box centered under the mouse.
    @Override
    protected void paintComponent(Graphics graphics) {
        if (text == null || mousePoint == null) {
            return;
        }

        Graphics2D graphics2D = (Graphics2D) graphics;
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics2D.setFont(getFont());

        FontMetrics metrics = graphics2D.getFontMetrics();
        int boxWidth = metrics.stringWidth(text) + 16;
        int boxHeight = metrics.getHeight() + 8;

        // Keeping the box inside the window when the mouse is near an edge.
        int x = Math.max(0, Math.min(mousePoint.x - boxWidth / 2, getWidth() - boxWidth));
        int y = Math.min(mousePoint.y + DISTANCE_BELOW_MOUSE, getHeight() - boxHeight);

        graphics2D.setColor(LABEL_BACKGROUND);
        graphics2D.fillRoundRect(x, y, boxWidth, boxHeight, 10, 10);
        graphics2D.setColor(LABEL_TEXT);
        graphics2D.drawRoundRect(x, y, boxWidth, boxHeight, 10, 10);
        graphics2D.drawString(text, x + 8, y + 4 + metrics.getAscent());
    }
}
