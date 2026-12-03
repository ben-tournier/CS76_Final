package gameClasses.pieces;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;

import gameClasses.board;

public class queen extends piece {

    public queen(int row, int col) {
        setPosition(row, col);
        this.pieceValue = 9;
    }

    public queen(boolean isWhite, int row, int col) {
        setColor(isWhite);
        setPosition(row, col);
        this.pieceValue = 9;
    }
    
    // See abstract class for function description.
    public ArrayList<int[]> getVisibleTiles(board gameBoard) {
        ArrayList<int[]> validMovements = new ArrayList<int[]>();

        piece[][] gameState = gameBoard.getBoardState();
        int boardRows = gameState.length;
        int boardColumns = gameState[0].length;

        int row = getRow();
        int col = getCol();

        // Iterating through each of the possible directions the queen can move.
        for (int rowDirection=-1; rowDirection<=1; rowDirection++) {
            for (int colDirection=-1; colDirection<=1; colDirection++) {

                // Skipping the combination representing the queen not moving.
                if (rowDirection == 0 && colDirection == 0) {
                    continue;
                }

                int directionScalar = 1; // Represents how far the queen is checking

                // Indefinitely iterating through the next tiles in the direction.
                // The stopping conditions are running out of board space or hitting another game piece.
                while (true) {

                    int rowChecking = row + rowDirection * directionScalar;
                    int colChecking = col + colDirection * directionScalar;

                    // Skipping combinations where the king would move off the board (the indexes are not valid).
                    if (rowChecking < 1 || rowChecking > boardRows || colChecking < 1 || colChecking > boardColumns) {
                        break;
                    }

                    piece tileChecking = gameBoard.getPiece(rowChecking, colChecking);

                    // If the board tile is empty.
                    if (tileChecking == null) {
                        int[] movementAdding = createArray(rowChecking, colChecking);
                        validMovements.add(movementAdding);
                    }

                    // If the board tile contains an opponent's piece.
                    else if (this.pieceIsWhite != tileChecking.pieceIsWhite) {
                        int[] movementAdding = createArray(rowChecking, colChecking);
                        validMovements.add(movementAdding);
                        break;
                    }

                    // If the board tile contains a friendly piece
                    else if (this.pieceIsWhite == tileChecking.pieceIsWhite) {
                        break;
                    }

                    directionScalar++;
                }
            }
        }

        return validMovements;
    }

    public queen copyPiece() {return new queen(this.pieceIsWhite(), getRow(), getCol());}

    // See abstract class for description.
    public BufferedImage getPieceImage() {

        String imagePath;

        if (this.pieceIsWhite() == true) {imagePath = "src/gameClasses/gamePieceImages/QueenWhite.png";}
        else {imagePath = "src/gameClasses/gamePieceImages/QueenBlack.png";}

        try {
            return ImageIO.read(new File(imagePath));
        }
        
        catch (IOException exception) {
            System.err.println("Could not load image.png: " + exception.getMessage());
            return null;
        }
    
    }

    public String toString() {return "queen";}
}
