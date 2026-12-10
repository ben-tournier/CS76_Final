package gameClasses.pieces;

import java.util.ArrayList;
import java.awt.Image;
import java.awt.image.BufferedImage;

import javax.swing.ImageIcon;

import gameClasses.board;
import gameClasses.effects.pieceEffect;

public abstract class piece {
    protected boolean pieceIsWhite;
    protected boolean hasMoved = false;

    private int row;
    private int col;

    // The special effects on this piece (see the effects folder). Empty in normal games.
    private ArrayList<pieceEffect> effects = new ArrayList<pieceEffect>();

    protected int pieceValue;

    // When implemented, will generate the tiles that the piece can see using its normal chess movement.
    // Will return as an ArrayList containing containing int arrays of length 2.
    // This will not take into consideration if the board state created by moving to a location would be valid.
    // Effects are NOT applied here. Everything outside the piece classes should call getVisibleTiles instead.
    public abstract ArrayList<int[]> getBaseMoves(board gameBoard);

    // Returns the tiles the piece can see after its effects have changed its normal moves.
    // Every part of the game (clicking, check, checkmate, the computer, fog) calls this,
    // so an effect only has to change the moves here for the whole game to follow it.
    public final ArrayList<int[]> getVisibleTiles(board gameBoard) {
        ArrayList<int[]> moves = getBaseMoves(gameBoard);

        for (pieceEffect effect : effects) {
            effect.modifyMoves(this, gameBoard, moves);
        }

        int boardSize = gameBoard.getBoardSize();

        // Removing tiles that are off the board, and tiles holding a piece this piece is not allowed to capture.
        moves.removeIf(move -> {
            if (move[0] < 1 || move[0] > boardSize || move[1] < 1 || move[1] > boardSize) {
                return true;
            }

            piece target = gameBoard.getPiece(move);

            if (target == null) {return false;}
            if (target.pieceIsWhite() == this.pieceIsWhite()) {return true;}

            return this.canCapture(target) == false || target.canBeCapturedBy(this) == false;
        });

        return moves;
    }

    // When implemented, this will return a copy of the subclass (without its effects).
    protected abstract piece copyBasePiece();

    // Returns a copy of the piece, including its effects and whether it has moved.
    // The board is copied to test moves (check, checkmate, the computer), so the copies need the effects too.
    public final piece copyPiece() {
        piece copy = copyBasePiece();

        copy.setColor(this.pieceIsWhite());
        copy.hasMoved = this.hasMoved;

        for (pieceEffect effect : effects) {
            copy.addEffect(effect.copyEffect());
        }

        return copy;
    }

    protected  void setRow(int newRow) {row=newRow;}
    protected  void setCol(int newCol) {col=newCol;}
    public void setPosition(int newRow, int newCol) {setRow(newRow); setCol(newCol);}
    public void setPosition(int[] position) {setRow(position[0]); setCol(position[1]);}

    protected  int getRow() {return row;}
    protected  int getCol() {return col;}
    public int[] getPosition() {return createArray(getRow(), getCol());}

    // Takes two integers and returns them as an array.
    // Reduces bloat since we create many arrays.
    protected int[] createArray(int row, int col) {
        int[] newArray = new int[2];

        newArray[0] = row;
        newArray[1] = col;

        return newArray;
    }

    // Returns the piece's color (white -> true, black -> false)
    public boolean pieceIsWhite() {return pieceIsWhite;}

    // Sets the piece's color (true -> white, black -> false)
    public void setColor(boolean isWhite) {pieceIsWhite = isWhite;}

    // When implemented each subclass will access and load the respective image.
    public abstract BufferedImage getPieceImage();

    // Gets the piece's image and then creates and returns the icon.
    public ImageIcon getPieceIcon(int imageSize) {
        BufferedImage pieceImage = getPieceImage();

        ImageIcon pieceIcon = new ImageIcon(pieceImage.getScaledInstance(imageSize, imageSize, Image.SCALE_SMOOTH));

        return pieceIcon;
    };

    public boolean hasMoved() {return hasMoved;}
    public void moved() {hasMoved = true;}

    // Adds an effect to the piece, returns the piece's effects, and returns true if it has any effects.
    public void addEffect(pieceEffect effect) {
        effects.add(effect);
        effect.onGiven(this);
    }
    public ArrayList<pieceEffect> getEffects() {return effects;}
    public boolean hasEffects() {return effects.size() > 0;}

    // Takes an effect off the piece (e.g. Armored once its armor is used up).
    public void removeEffect(pieceEffect effect) {effects.remove(effect);}

    // Returns false if one of this piece's effects stops it from capturing the target.
    public boolean canCapture(piece target) {
        for (pieceEffect effect : effects) {
            if (effect.canCapture(this, target) == false) {return false;}
        }
        return true;
    }

    // Returns false if one of this piece's effects stops the attacker from capturing it.
    public boolean canBeCapturedBy(piece attacker) {
        for (pieceEffect effect : effects) {
            if (effect.canBeCaptured(this, attacker) == false) {return false;}
        }
        return true;
    }

    public int getValue() {return this.pieceValue;}
}
