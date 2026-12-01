package gameClasses.effects;

import java.util.ArrayList;

import gameClasses.board;
import gameClasses.pieces.king;
import gameClasses.pieces.knight;
import gameClasses.pieces.piece;

// Knight Blood: the piece can also move like a knight.
public class knightBlood extends pieceEffect {

    public String getName() {return "Knight Blood";}
    public String getDescription() {return "Can also move like a knight.";}
    public pieceEffect copyEffect() {return new knightBlood();}

    // A knight already moves like a knight, so it would do nothing there.
    // Not given to kings, since the game does not stop a king from jumping into check.
    public boolean canApplyTo(piece pieceChecking) {
        return (pieceChecking instanceof knight) == false && (pieceChecking instanceof king) == false;
    }

    // Puts a pretend knight on the owner's square and adds every move it could make.
    public void modifyMoves(piece owner, board gameBoard, ArrayList<int[]> moves) {
        int[] position = owner.getPosition();
        knight pretendKnight = new knight(owner.pieceIsWhite(), position[0], position[1]);

        moves.addAll(pretendKnight.getBaseMoves(gameBoard));
    }
}
