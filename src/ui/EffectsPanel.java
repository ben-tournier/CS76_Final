package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;

import gameClasses.effects.effectList;
import gameClasses.effects.pieceEffect;

// The Random Effects screen. It looks like the start menu.
//     Top row: a number for each effect, picking how many pieces on each side get it (hover over a name to see what it does).
//     Middle row: the total number of effects each side gets.
//     Bottom row: a Start Game button, and a Settings button that opens the effect settings screen
//                 (whether effects go on random or chosen pieces, and whether the opponent's effects are shown).
// Both sides get the same effects, but not always on the same pieces. A piece can only have one effect.
// The game uses the mode and color picked on the options screen.
public class EffectsPanel extends JPanel {

    // The most pieces on each side that can get the same effect.
    private static final int MAX_PER_EFFECT = 8;

    private GameOptions options;
    private JButton startButton;
    private JLabel totalLabel;

    // onStart is run when Start Game is clicked. The choices are already saved in options by then.
    // onSettings is run when Settings is clicked (e.g. show the effect settings screen).
    public EffectsPanel(GameOptions options, Runnable onStart, Runnable onSettings, Runnable onBack) {
        this.options = options;

        MenuParts.styleScreen(this);

        JPanel rows = new JPanel(new BorderLayout(0, 8));
        rows.setOpaque(false);
        rows.add(createEffectRow(), BorderLayout.NORTH);
        rows.add(createTotalRow(), BorderLayout.CENTER);
        rows.add(createButtonRow(onStart, onSettings), BorderLayout.SOUTH);

        add(MenuParts.createTopBar("Random Effects", onBack), BorderLayout.NORTH);
        add(rows, BorderLayout.CENTER);

        updateTotal();
    }

    // Makes the row with a name and a number for each effect in effectList.
    private JPanel createEffectRow() {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(StartMenuPanel.LIGHT);
        row.setPreferredSize(new Dimension(180 * 3, 150));

        JLabel label = new JLabel("How many of each effect (hover for details)", SwingConstants.CENTER);
        label.setFont(new Font("Dialog", Font.BOLD, 21));

        // Three effects per line, so new effects just add more lines.
        JPanel effectHolder = new JPanel(new GridLayout(0, 3, 5, 5));
        effectHolder.setOpaque(false);

        for (pieceEffect effect : effectList.getAllEffects()) {
            effectHolder.add(createEffectPicker(effect));
        }

        row.add(label, BorderLayout.NORTH);
        row.add(effectHolder, BorderLayout.CENTER);

        return row;
    }

    // Makes one effect's name with a number next to it (0 turns the effect off).
    private JPanel createEffectPicker(pieceEffect effect) {
        String name = effect.getName();

        JPanel picker = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        picker.setOpaque(false);
        picker.setToolTipText(effect.getDescription());

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Dialog", Font.PLAIN, 16));
        nameLabel.setToolTipText(effect.getDescription());

        JSpinner countSpinner = new JSpinner(new SpinnerNumberModel(options.getEffectCount(name), 0, MAX_PER_EFFECT, 1));
        countSpinner.setFont(new Font("Dialog", Font.PLAIN, 16));
        countSpinner.addChangeListener(e -> {
            options.setEffectCount(name, (Integer) countSpinner.getValue());
            updateTotal();
        });

        // Not letting the person type in the box, so only the arrows can change the number.
        ((JSpinner.DefaultEditor) countSpinner.getEditor()).getTextField().setEditable(false);

        picker.add(countSpinner);
        picker.add(nameLabel);

        return picker;
    }

    // Makes the row showing the total number of effects each side gets.
    private JPanel createTotalRow() {
        JPanel row = new JPanel(new GridLayout(2, 1));
        row.setBackground(StartMenuPanel.DARK);
        row.setPreferredSize(new Dimension(180 * 3, 100));

        JLabel label = new JLabel("Effects per side", SwingConstants.CENTER);
        label.setFont(new Font("Dialog", Font.BOLD, 21));

        totalLabel = new JLabel("", SwingConstants.CENTER);
        totalLabel.setFont(new Font("Dialog", Font.PLAIN, 16));

        row.add(label);
        row.add(totalLabel);

        return row;
    }

    // Makes the Start Game and Settings buttons side by side.
    private JPanel createButtonRow(Runnable onStart, Runnable onSettings) {
        JPanel buttonRow = new JPanel(new GridLayout(1, 2, 8, 8));
        buttonRow.setOpaque(false);
        buttonRow.setPreferredSize(new Dimension(180 * 3, 120));

        startButton = createTileButton("Start Game", "Uses the mode and color from Options", StartMenuPanel.LIGHT);
        JButton settingsButton = createTileButton("Settings", "Random or chosen pieces, hidden effects", StartMenuPanel.DARK);

        startButton.addActionListener(e -> onStart.run());
        settingsButton.addActionListener(e -> onSettings.run());

        buttonRow.add(startButton);
        buttonRow.add(settingsButton);

        return buttonRow;
    }

    // Makes one button styled like a tile on the start menu.
    private JButton createTileButton(String title, String subtitle, Color background) {
        String text = "<html><center>"
                + "<span style='font-size:16pt'><b>" + title + "</b></span><br>"
                + "<span style='font-size:10pt'>" + subtitle + "</span>"
                + "</center></html>";

        JButton tileButton = new JButton(text);
        tileButton.setBackground(background);
        tileButton.setFocusPainted(false);
        tileButton.setBorderPainted(false);
        tileButton.setOpaque(true);

        return tileButton;
    }

    // Shows the new total, and only lets the game start if at least one effect is turned on.
    // Each side only has 16 pieces, so extra effects that do not fit are skipped when the game starts.
    private void updateTotal() {
        int total = options.getTotalEffectCount();

        if (total > 16) {
            totalLabel.setText(total + " (only 16 pieces per side, so some will be skipped)");
        }
        else {
            totalLabel.setText("" + total);
        }

        startButton.setEnabled(total > 0);
    }
}
