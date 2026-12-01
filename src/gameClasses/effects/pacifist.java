package gameClasses.effects;

import gameClasses.pieces.king;
import gameClasses.pieces.piece;

// Pacifist: the piece can no longer capture or be captured. It is only used to block.
public class pacifist extends pieceEffect {

    public String getName() {return "Pacifist";}
    public String getDescription() {return "Cannot capture and cannot be captured. A moveable wall.";}
    public pieceEffect copyEffect() {return new pacifist();}

    // A king that cannot be captured could never be checkmated.
    public boolean canApplyTo(piece pieceChecking) {return (pieceChecking instanceof king) == false;}

    public boolean canCapture(piece owner, piece target) {return false;}
    public boolean canBeCaptured(piece owner, piece attacker) {return false;}
}
