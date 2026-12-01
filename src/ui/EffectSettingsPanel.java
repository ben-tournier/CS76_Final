package ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.JPanel;
import javax.swing.JRadioButton;

import ui.GameOptions.AssignChoice;
import ui.GameOptions.OpponentEffectsChoice;

// The effect settings screen, opened from the Random Effects screen. It looks like the options screen.
//     Effect pieces: Random (effects go on random pieces) or Choose (each player clicks their pieces before the first move).
//     Opponent's effects: Shown (both players see every effect) or Hidden (each player only sees their own effects).
// Every click is saved to the GameOptions object right away, so the Back button only has to go back to the effects screen.
public class EffectSettingsPanel extends JPanel {
    private GameOptions options;

    public EffectSettingsPanel(GameOptions options, Runnable onBack) {
        this.options = options;

        MenuParts.styleScreen(this);
        add(MenuParts.createTopBar("Effect Settings", onBack), BorderLayout.NORTH);
        add(createSettingRows(), BorderLayout.CENTER);
    }

    // Makes the two rows of choices, colored like board squares.
    private JPanel createSettingRows() {
        JPanel rows = new JPanel(new GridLayout(2, 1, 8, 8));
        rows.setOpaque(false);

        // Effect pieces row
        JRadioButton randomButton = MenuParts.createRadioButton("Random", options.getAssignChoice() == AssignChoice.RANDOM);
        JRadioButton chooseButton = MenuParts.createRadioButton("Choose", options.getAssignChoice() == AssignChoice.CHOOSE);

        randomButton.setToolTipText("Effects go on random pieces");
        chooseButton.setToolTipText("Each player clicks their own pieces to give them effects before the first move");

        randomButton.addActionListener(e -> options.setAssignChoice(AssignChoice.RANDOM));
        chooseButton.addActionListener(e -> options.setAssignChoice(AssignChoice.CHOOSE));

        // Opponent's effects row
        JRadioButton shownButton = MenuParts.createRadioButton("Shown", options.getOpponentEffectsChoice() == OpponentEffectsChoice.SHOWN);
        JRadioButton hiddenButton = MenuParts.createRadioButton("Hidden", options.getOpponentEffectsChoice() == OpponentEffectsChoice.HIDDEN);

        shownButton.setToolTipText("Both players can see every effect");
        hiddenButton.setToolTipText("Each player only sees the effects on their own pieces until the game ends");

        shownButton.addActionListener(e -> options.setOpponentEffectsChoice(OpponentEffectsChoice.SHOWN));
        hiddenButton.addActionListener(e -> options.setOpponentEffectsChoice(OpponentEffectsChoice.HIDDEN));

        rows.add(MenuParts.createRow("Effect pieces", StartMenuPanel.LIGHT, 25, randomButton, chooseButton));
        rows.add(MenuParts.createRow("Opponent's effects", StartMenuPanel.DARK, 25, shownButton, hiddenButton));

        return rows;
    }
}
