package gameClasses.effects;

import gameClasses.board;
import gameClasses.player;
import gameClasses.pieces.king;
import gameClasses.pieces.piece;

// Armored: the piece survives the first time it is captured.
// Instead of being removed it is sent back to the square it started the game on (or the closest empty square
// if that one is taken), and it loses its armor. The second capture removes it like normal.
// Explosions (see explosive) go through armor.
public class armored extends pieceEffect {

    // The square the piece started the game on, set when the effect is given to the piece.
    private int[] startingSquare;

    public armored() {}

    // Used by copyEffect, so the copy remembers the same starting square.
    private armored(int[] startingSquare) {
        this.startingSquare = startingSquare;
    }

    public String getName() {return "Armored";}
    public String getDescription() {return "Survives the first capture: it goes back to its starting square and loses its armor.";}
    public pieceEffect copyEffect() {return new armored(startingSquare);}

    // Capturing the king ends the game, so a king could never use its armor.
    public boolean canApplyTo(piece pieceChecking) {return (pieceChecking instanceof king) == false;}

    // Remembers where the piece is now as its starting square.
    // A copy already knows its starting square, so it is not changed.
    public void onGiven(piece owner) {
        if (startingSquare == null) {
            startingSquare = owner.getPosition();
        }
    }

    // See pieceEffect for function description.
    public void onCaptured(piece owner, piece attacker, board gameBoard, player ownerPlayer, player attackerPlayer) {
        int[] safeSquare = findSafeSquare(gameBoard);

        // The board is completely full, so there is nowhere to send the piece and it stays captured.
        if (safeSquare == null) {
            return;
        }

        // The armor is used up.
        owner.removeEffect(this);

        // Putting the piece back on the board, and back in its player's pieces (the capture took it out of the list).
        owner.setPosition(safeSquare);
        gameBoard.placePiece(owner, safeSquare);

        if (ownerPlayer != null && ownerPlayer.getPieces().contains(owner) == false) {
            ownerPlayer.addPiece(owner);
        }
    }

    // Returns the starting square if it is empty, otherwise the closest empty square to it.
    // Squares are checked in rings around the starting square, one square further out each time.
    // Returns null if every square on the board is taken.
    private int[] findSafeSquare(board gameBoard) {
        int boardSize = gameBoard.getBoardSize();

        for (int distance = 0; distance < boardSize; distance++) {
            for (int row = startingSquare[0] - distance; row <= startingSquare[0] + distance; row++) {
                for (int col = startingSquare[1] - distance; col <= startingSquare[1] + distance; col++) {

                    // Only checking the squares on the edge of the ring (the inside was checked already).
                    boolean onRing = Math.abs(row - startingSquare[0]) == distance || Math.abs(col - startingSquare[1]) == distance;

                    if (onRing == false || row < 1 || row > boardSize || col < 1 || col > boardSize) {
                        continue;
                    }

                    if (gameBoard.getPiece(row, col) == null) {
                        return new int[] {row, col};
                    }
                }
            }
        }

        return null;
    }
}
