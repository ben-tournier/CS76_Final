package gameClasses;

import java.util.ArrayList;
import gameClasses.pieces.piece;
import gameClasses.pieces.king;

public class player {
    private boolean controlsWhite;
    private ArrayList<piece> playerPieces;
    private player connectedPlayer;

    public player(boolean controlsWhite) {
        this.controlsWhite = controlsWhite;
        this.playerPieces = new ArrayList<piece>();
    }

    public boolean controlsWhite() {return controlsWhite;}

    // When implemented this function will get the type the user wants to promote a pawn into.
    public void promptForPromotion() {}

    public void addPiece(piece newPiece) {playerPieces.add(newPiece);}
    public ArrayList<piece> getPieces() {return playerPieces;}

    // Returns the position of the player's king.
    // Finds the position by iterating through a player's pieces.
    public int[] getKingPosition() {

        for (piece piece : playerPieces) {

            // This statement is true if the piece is of type king.
            // Credit to https://hyperskill.org/university/java/runtime-type-checking-in-java for where I (Christian) learned this
            if (piece instanceof king) {
                return piece.getPosition();
            }
        }

        // There should always be a king if you are looking for one, so throw a runtime exception if not.
        throw new RuntimeException(this.toString() + " has no king");
    }

    // Returns a copy of the player (does not copy pieces)
    public player copyPlayer() {return new player(controlsWhite());}

    // Returns a boolean representing if the player has a that can see the tile at the passed position.
    // Returns true if the player does have a piece that can see the tile, false otherwise.
    public boolean canSeeTile(board gameBoard, int rowChecking, int colChecking) {
        for (piece piece : playerPieces) {

            if (piece instanceof king) {
                continue;
            }

            ArrayList<int[]> visibleTiles = piece.getVisibleTiles(gameBoard);

            for (int[] position : visibleTiles) {
                if (position[0] == rowChecking && position[1] == colChecking) {
                    return true;
                }
            }
        }
        
        return false;
    }

    // Overloads the function above to take an array.
    public boolean canSeeTile(board gamBoard, int[] positionChecking) {
        return canSeeTile(gamBoard, positionChecking[0], positionChecking[1]);
    }

    public void getPieces(piece[][] boardState) {
        for (piece[] row : boardState) {
            for (piece piece : row) {
                if (piece == null) {
                    continue;
                }

                if (piece.pieceIsWhite() == controlsWhite) {
                    playerPieces.add(piece);
                }
            }
        }
    }

    public void connectOpponent(player playerConnecting) {connectedPlayer = playerConnecting;}
    public player getOpponent() {return connectedPlayer;}

    public int getBoardValue() {
        int totalPieceValue = 0;

        for (piece piece : playerPieces) {
            totalPieceValue += piece.getValue();
        }

        return totalPieceValue;
    }
}
