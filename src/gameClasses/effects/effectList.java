package gameClasses.effects;

import java.util.ArrayList;
import java.util.Map;
import java.util.Random;

import gameClasses.player;
import gameClasses.pieces.piece;

// The one place that knows every effect that exists, and hands them out to pieces at the start of a game.
public class effectList {
    private static Random random = new Random();

    // Every effect in the game. Add new effects here so they show up in the menu.
    public static ArrayList<pieceEffect> getAllEffects() {
        ArrayList<pieceEffect> allEffects = new ArrayList<pieceEffect>();

        allEffects.add(new knightBlood());
        allEffects.add(new pacifist());
        allEffects.add(new necromancer());
        allEffects.add(new explosive());
        allEffects.add(new mimic());
        allEffects.add(new armored());

        return allEffects;
    }

    // Returns the effects used this game. Both players get these same effects.
    // effectCounts holds how many of each effect each side gets, by the effect's name (picked on the effects screen).
    // e.g. {Explosive=5, Mimic=1} returns five Explosive effects and one Mimic effect.
    public static ArrayList<pieceEffect> getEffectsFromCounts(Map<String, Integer> effectCounts) {
        ArrayList<pieceEffect> effects = new ArrayList<pieceEffect>();

        for (pieceEffect effect : getAllEffects()) {
            int count = effectCounts.getOrDefault(effect.getName(), 0);

            for (int i = 0; i < count; i++) {
                effects.add(effect.copyEffect());
            }
        }

        return effects;
    }

    // Returns true if the player has at least one piece the effect can still go on.
    public static boolean hasPieceForEffect(player owner, pieceEffect effect) {
        return pickPiece(owner, effect) != null;
    }

    // Returns true if the effect is allowed to go on the piece.
    // A piece can only have one effect, and some effects cannot go on some pieces (e.g. Pacifist on a king).
    public static boolean canGiveEffect(piece pieceChecking, pieceEffect effect) {
        return pieceChecking.hasEffects() == false && effect.canApplyTo(pieceChecking);
    }

    // Gives each of the passed effects to a random piece of the player's.
    // Each player's pieces are picked on their own, so both sides can have the same effects on different pieces.
    public static void assignRandomEffects(player owner, ArrayList<pieceEffect> effects) {
        for (pieceEffect effect : effects) {
            piece pickedPiece = pickPiece(owner, effect);

            // Skipping the effect if there is no piece left that it can go on.
            if (pickedPiece != null) {
                pickedPiece.addEffect(effect.copyEffect());
            }
        }
    }

    // Returns a random piece of the player's that the effect can go on, or null if there are none.
    private static piece pickPiece(player owner, pieceEffect effect) {
        ArrayList<piece> options = new ArrayList<piece>();

        for (piece pieceChecking : owner.getPieces()) {
            if (canGiveEffect(pieceChecking, effect)) {
                options.add(pieceChecking);
            }
        }

        if (options.size() == 0) {
            return null;
        }

        return options.get(random.nextInt(options.size()));
    }
}
