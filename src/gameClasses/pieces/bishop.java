package gameClasses.pieces;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;

import gameClasses.board;

public class bishop extends piece {

    public bishop(int row, int col) {
        setPosition(row, col);
        this.pieceValue = 3;
    }

    public bishop(boolean isWhite, int row, int col) {
        setColor(isWhite);
        setPosition(row, col);
        this.pieceValue = 3;
    }
    
    // See abstract class for function description.
    public ArrayList<int[]> getBaseMoves(board gameBoard) {
        ArrayList<int[]> validMovements = new ArrayList<int[]>();

        piece[][] gameState = gameBoard.getBoardState();
        int boardRows = gameState.length;
        int boardColumns = gameState[0].length;

        int row = getRow();
        int col = getCol();

        int[] rowDirections = createArray(-1, 1);
        int[] colDirections = createArray(-1, 1);

        // Iterating through each of the possible directions the bishop can use.
        for (int rowDirection : rowDirections) {
            for (int colDirection : colDirections) {

                int directionScalar = 1; // Represents how far the bishop is checking

                // Indefinitely iterating through the tiles in the direction.
                // The stopping conditions are running out of board space or hitting another game piece.
                while (true) {

                    int rowChecking = row + rowDirection * directionScalar;
                    int colChecking = col + colDirection * directionScalar;

                    // Breaking the loop for this direction if the bishop would move off the board.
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

    public bishop copyBasePiece() {return new bishop(pieceIsWhite(), getRow(), getCol());}

    // See abstract class for description.
    public BufferedImage getPieceImage() {

        String imagePath;

        if (this.pieceIsWhite() == true) {imagePath = "src/gameClasses/gamePieceImages/BishopWhite.png";}
        else {imagePath = "src/gameClasses/gamePieceImages/BishopBlack.png";}

        try {
            return ImageIO.read(new File(imagePath));
        }
        
        catch (IOException exception) {
            System.err.println("Could not load image.png: " + exception.getMessage());
            return null;
        }
    
    }

    public String toString() {return "bishop";}
}
