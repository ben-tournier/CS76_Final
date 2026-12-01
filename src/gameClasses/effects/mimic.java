package gameClasses.effects;

import java.util.ArrayList;

import gameClasses.board;
import gameClasses.pieces.king;
import gameClasses.pieces.piece;

// Mimic: on top of its own moves, the piece can move like the last piece its side moved.
// e.g. if white last moved a bishop, a white Mimic can also move diagonally this turn.
public class mimic extends pieceEffect {

    public String getName() {return "Mimic";}
    public String getDescription() {return "Can also move like the last piece its side moved.";}
    public pieceEffect copyEffect() {return new mimic();}

    // Not given to kings, since the game does not stop a king from moving far into check (e.g. copying a queen).
    public boolean canApplyTo(piece pieceChecking) {return (pieceChecking instanceof king) == false;}

    // See pieceEffect for function description.
    public void modifyMoves(piece owner, board gameBoard, ArrayList<int[]> moves) {
        piece lastMoved = gameBoard.getLastMovedPiece(owner.pieceIsWhite());

        // Nothing to copy yet, or the mimic itself was the last piece moved.
        if (lastMoved == null || lastMoved == owner) {
            return;
        }

        // Making a copy of the last moved piece and standing it on the mimic's square.
        piece pretendPiece = lastMoved.copyPiece();
        pretendPiece.setPosition(owner.getPosition());
        pretendPiece.setColor(owner.pieceIsWhite());

        // Marking it as moved so a copied king does not try to castle and a copied pawn cannot move two.
        pretendPiece.moved();

        // getBaseMoves (not getVisibleTiles) so the copy's own effects are not used.
        moves.addAll(pretendPiece.getBaseMoves(gameBoard));
    }
}
