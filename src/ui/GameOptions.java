package ui;

import java.util.HashMap;

import gameClasses.effects.effectList;
import gameClasses.effects.pieceEffect;
import gameClasses.boardSetup;

// Holds the choices made on the options screen.
// The start menu keeps one of these and passes it to the game when it starts.
public class GameOptions {

    // The color the person wants to play as against the computer.
    public enum ColorChoice {WHITE, BLACK, RANDOM}

    // Who the person is playing against.
    public enum ModeChoice {TWO_PLAYER, VS_COMPUTER}

    // How the effects are put on pieces in Random Effects mode: on random pieces, or on pieces the players click.
    public enum AssignChoice {RANDOM, CHOOSE}

    // Whether each player can see which of the opponent's pieces have effects in Random Effects mode.
    public enum OpponentEffectsChoice {SHOWN, HIDDEN}

    // vs Computer is the default mode, and the person plays white unless they pick something else.
    private ColorChoice colorChoice = ColorChoice.WHITE;
    private ModeChoice modeChoice = ModeChoice.VS_COMPUTER;

    // How many minutes each player gets on the chess clock. 0 means the game is not timed, which is the default.
    private int timerMinutes = 0;

    // Random Effects mode: how many pieces on each side get each effect, by the effect's name.
    // Every effect starts at 1.
    private HashMap<String, Integer> effectCounts = new HashMap<String, Integer>();
    private AssignChoice assignChoice = AssignChoice.RANDOM;
    private OpponentEffectsChoice opponentEffectsChoice = OpponentEffectsChoice.SHOWN;

    public GameOptions() {
        for (pieceEffect effect : effectList.getAllEffects()) {
            effectCounts.put(effect.getName(), 1);
        }
    }

    public ColorChoice getColorChoice() {return colorChoice;}
    public ModeChoice getModeChoice() {return modeChoice;}

    public void setColorChoice(ColorChoice newColorChoice) {colorChoice = newColorChoice;}
    public void setModeChoice(ModeChoice newModeChoice) {modeChoice = newModeChoice;}

    public int getTimerMinutes() {return timerMinutes;}
    public void setTimerMinutes(int newTimerMinutes) {timerMinutes = newTimerMinutes;}

    public HashMap<String, Integer> getEffectCounts() {return effectCounts;}
    public AssignChoice getAssignChoice() {return assignChoice;}
    public OpponentEffectsChoice getOpponentEffectsChoice() {return opponentEffectsChoice;}

    // Returns how many pieces on each side get the passed effect (0 if it is turned off).
    public int getEffectCount(String effectName) {return effectCounts.getOrDefault(effectName, 0);}

    // Sets how many pieces on each side get the passed effect.
    public void setEffectCount(String effectName, int count) {effectCounts.put(effectName, count);}

    // Returns how many effects each side gets in total.
    public int getTotalEffectCount() {
        int total = 0;

        for (int count : effectCounts.values()) {
            total += count;
        }

        return total;
    }

    public void setAssignChoice(AssignChoice newAssignChoice) {assignChoice = newAssignChoice;}
    public void setOpponentEffectsChoice(OpponentEffectsChoice newOpponentEffectsChoice) {opponentEffectsChoice = newOpponentEffectsChoice;}

    // How many pieces to start with, picked on the custom board screen. Only used by Custom Board games.
    private boardSetup.PieceAmount pieceAmount = boardSetup.PieceAmount.NORMAL;

    public boardSetup.PieceAmount getPieceAmount() {return pieceAmount;}
    public void setPieceAmount(boardSetup.PieceAmount newPieceAmount) {pieceAmount = newPieceAmount;}
}
