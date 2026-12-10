package gameClasses.effects;

import java.util.ArrayList;

import gameClasses.board;
import gameClasses.player;
import gameClasses.pieces.piece;

// The base class for every special effect a piece can have.
// Every hook below does nothing by default, so an effect only overrides the ones it needs.
// To add a new effect:
//     Make a new file in this folder that extends pieceEffect.
//     Fill in getName, getDescription and copyEffect, then override the hooks it needs.
//     Add it to the list in effectList.getAllEffects so it shows up in the menu.
public abstract class pieceEffect {

    // The name shown in the menu and when hovering over a piece, e.g. "Knight Blood".
    public abstract String getName();

    // One sentence explaining what the effect does.
    public abstract String getDescription();

    // Returns a new copy of this effect.
    // The board is copied to test moves (check, checkmate, the computer), and the copied pieces need their own effects.
    public abstract pieceEffect copyEffect();

    // Returns false if this effect should never be given to the passed piece (e.g. Pacifist on a king).
    public boolean canApplyTo(piece pieceChecking) {return true;}

    // Called when the effect is put on a piece (e.g. Armored remembers the piece's starting square).
    public void onGiven(piece owner) {}

    // Called every time the owner's moves are worked out. Add or remove tiles from moves.
    // Tiles off the board or holding a friendly piece are removed afterwards, so they do not need to be checked here.
    public void modifyMoves(piece owner, board gameBoard, ArrayList<int[]> moves) {}

    // Return false to stop the owner from capturing the target.
    public boolean canCapture(piece owner, piece target) {return true;}

    // Return false to stop the attacker from capturing the owner.
    public boolean canBeCaptured(piece owner, piece attacker) {return true;}

    // Called after the owner captures a piece. The owner is already on its new square.
    //     fromSquare is the square the owner moved from.
    //     ownerPlayer is the player who controls the owner (can be null in old test code).
    public void onCapture(piece owner, piece victim, int[] fromSquare, board gameBoard, player ownerPlayer) {}

    // Called after the owner is captured. The attacker has already moved (onto the owner's old square, or next to it after en passant).
    //     ownerPlayer is the player who controlled the owner, attackerPlayer controls the attacker (either can be null in old test code).
    public void onCaptured(piece owner, piece attacker, board gameBoard, player ownerPlayer, player attackerPlayer) {}
}
