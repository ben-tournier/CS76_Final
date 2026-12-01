package gameClasses.effects;

import gameClasses.board;
import gameClasses.player;
import gameClasses.pieces.pawn;
import gameClasses.pieces.piece;

// Necromancer: after the piece captures, a new pawn of its color appears on the square it just left.
public class necromancer extends pieceEffect {

    public String getName() {return "Necromancer";}
    public String getDescription() {return "After capturing, leaves a new pawn on the square it moved from.";}
    public pieceEffect copyEffect() {return new necromancer();}

    // See pieceEffect for function description.
    public void onCapture(piece owner, piece victim, int[] fromSquare, board gameBoard, player ownerPlayer) {

        // Only raising the pawn if the square is still empty, in case another effect already put something there.
        if (gameBoard.getPiece(fromSquare) != null) {
            return;
        }

        pawn raisedPawn = new pawn(fromSquare[0], fromSquare[1]);
        raisedPawn.setColor(owner.pieceIsWhite());
        raisedPawn.moved(); // Raised pawns cannot do the two square first move.

        if (ownerPlayer != null) {
            gameBoard.spawnPiece(raisedPawn, ownerPlayer, fromSquare);
        }
        else {
            gameBoard.placePiece(raisedPawn, fromSquare);
        }
    }
}
