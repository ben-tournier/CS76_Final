package gameClasses.effects;

import gameClasses.board;
import gameClasses.player;
import gameClasses.pieces.king;
import gameClasses.pieces.piece;

// Explosive: when the piece is captured it explodes, removing every piece on the 8 squares around it
// and the piece that captured it. Both colors are hit. Kings are not hurt by explosions.
public class explosive extends pieceEffect {

    public String getName() {return "Explosive";}
    public String getDescription() {return "When captured, destroys the capturing piece and every piece next to it (kings are safe).";}
    public pieceEffect copyEffect() {return new explosive();}

    // Capturing the king already ends the game, so exploding it would never matter.
    public boolean canApplyTo(piece pieceChecking) {return (pieceChecking instanceof king) == false;}

    // See pieceEffect for function description.
    public void onCaptured(piece owner, piece attacker, board gameBoard, player ownerPlayer, player attackerPlayer) {
        int[] center = owner.getPosition();
        int boardSize = gameBoard.getBoardSize();

        // Checking the captured piece's square and the 8 squares around it.
        // The attacker is always one of these (on the center square, or next to it after an en passant capture).
        for (int rowChange = -1; rowChange <= 1; rowChange++) {
            for (int colChange = -1; colChange <= 1; colChange++) {
                int row = center[0] + rowChange;
                int col = center[1] + colChange;

                if (row < 1 || row > boardSize || col < 1 || col > boardSize) {
                    continue;
                }

                piece caughtInBlast = gameBoard.getPiece(row, col);

                if (caughtInBlast == null || caughtInBlast instanceof king) {
                    continue;
                }

                gameBoard.removePiece(row, col, ownerPlayer, attackerPlayer);
            }
        }
    }
}
