package gameClasses;

import java.util.ArrayList;

import gameClasses.pieces.bishop;
import gameClasses.pieces.king;
import gameClasses.pieces.knight;
import gameClasses.pieces.pawn;
import gameClasses.pieces.piece;
import gameClasses.pieces.queen;
import gameClasses.pieces.rook;
import gameClasses.effects.pieceEffect;

public class board {
    piece[][] boardState;
    int boardSize;
    piece lastMovedPiece;

    // The last piece each side moved. Used by the Mimic effect.
    piece lastMovedByWhite;
    piece lastMovedByBlack;

    public board(int size){
        boardSize = size;
        boardState = new piece[boardSize][boardSize];
    }

    // Returns a copy of the board state containing copies of the pieces.
    // Will be used for testing a state's validity without losing the original state.
    public piece[][] copyBoardState() {
        piece[][] boardCopy = new piece[boardSize][boardSize];

        for (int rowIndex=0; rowIndex<boardSize; rowIndex++) {
            for (int columnIndex=0; columnIndex<boardSize; columnIndex++) {

                if (boardState[rowIndex][columnIndex] == null) {
                    continue;
                }

                boardCopy[rowIndex][columnIndex] = boardState[rowIndex][columnIndex].copyPiece();
            }
        }

        return boardCopy;
    }

    // Returns a copy of this object containing a copy of the board state
    public board copyBoard() {
        piece[][] copiedState = copyBoardState();

        board copiedBoard = new board(boardSize);
        copiedBoard.setBoardState(copiedState);

        // Carrying over the last piece each side moved, so Mimic works the same on the copy.
        copiedBoard.lastMovedByWhite = findCopy(lastMovedByWhite, copiedState);
        copiedBoard.lastMovedByBlack = findCopy(lastMovedByBlack, copiedState);

        return copiedBoard;
    }

    // Returns the copy of the passed piece in the copied board state.
    // If the piece is no longer on the board, the original is returned (Mimic only needs to know what type it was).
    private piece findCopy(piece original, piece[][] copiedState) {
        if (original == null) {return null;}

        int[] position = original.getPosition();

        if (getPiece(position) == original) {
            return copiedState[position[0] - 1][position[1] - 1];
        }

        return original;
    }

    // Returns the 2d array containing the pieces
    public piece[][] getBoardState() {return boardState;}

    // Takes a board state and sets this object's board to it
    public void setBoardState(piece[][] newBoardState) {boardState = newBoardState;}

    //  Determines if the game is over.
    //  Returns true if the game is over, false otherwise.
    //  Currently the game ends if a player has no possible moves, though more could be added.
    public boolean isGameOver(player attackingPlayer, player defendingPlayer) {

        // Iterating through the defending player's pieces to see if there is a valid move.
        for (piece piece : defendingPlayer.getPieces()) {

            int[] piecePosition = piece.getPosition();
            int pieceRow = piecePosition[0];
            int pieceCol = piecePosition[1];

            ArrayList<int[]> possibleMoves = piece.getVisibleTiles(this);

            // Iterating through the tiles the piece can see.
            for (int[] move : possibleMoves) {
                
                // The cloned players must be built from the cloned board's own pieces.
                // (Building them from a second copy meant a captured piece was never removed from the
                // attacker's list, so capturing the checking piece still looked like check.)
                board clonedBoard = copyBoard();
                piece[][] clonedBoardState = clonedBoard.getBoardState();
                piece clonedPiece = clonedBoardState[pieceRow - 1][pieceCol - 1];

                // This following section is recreating the players and assigning the pieces to them.
                // This will allow the cloned board to use the 'playerIsInCheck' function.
                player clonedAttacker = attackingPlayer.copyPlayer();
                player clonedDefender = defendingPlayer.copyPlayer();

                clonedAttacker.connectOpponent(clonedDefender);
                clonedDefender.connectOpponent(clonedAttacker);

                clonedAttacker.getPieces(clonedBoardState);
                clonedDefender.getPieces(clonedBoardState);

                // Simulating moving the piece to see if the created state is valid
                clonedBoard.movePiece(clonedAttacker, clonedPiece, move[0], move[1]);

                // If the hypothetical move by the defending player created a state where they are not in check the game is not over.
                if (clonedBoard.playerIsInCheck(clonedAttacker, clonedDefender) == false) {
                    return false;
                }
            }
        }

        return true;
    }

    // Returns true if the attacking player has a piece that can see the defending player's king.
    public boolean playerIsInCheck(player attackingPlayer, player defendingPlayer) {

        // Get the position of the king we are checking.
        int[] kingPosition = new int[2];
        for (int row=1; row<=getBoardSize(); row++) {
            for (int col=1;col<=getBoardSize(); col++) {
                piece pieceChecking = getPiece(row, col);

                if (pieceChecking == null) {continue;}

                if (pieceChecking instanceof king && pieceChecking.pieceIsWhite() == defendingPlayer.controlsWhite()) {
                    kingPosition = pieceChecking.getPosition();
                }
            }
        }

        // Iterate through each attacking player's pieces.
        for (piece attackingPiece : attackingPlayer.getPieces()) {

            // Get the squares that the attacking piece can see.
            if (attackingPiece == null) {
                continue;
            }

            ArrayList<int[]> squaresAttacking = attackingPiece.getVisibleTiles(this);

            // iterate through each of the squares the attacking piece can see
            for (int[] squareAttacking : squaresAttacking) {

                // If the current square has the defending king's position return true
                // Checking by element as comparing the arrays did not work.
                if (squareAttacking[0] == kingPosition[0] && squareAttacking[1] == kingPosition[1]) {
                    return true;
                }
            }
        }

        return false;
    }

    // Places the passed piece at the given position.
    // To place at the correct spot we must convert the position to an index.
    public void placePiece(piece piecePlacing, int newRow, int newCol) {
        boardState[newRow - 1][newCol - 1] = piecePlacing;
    }

    // Overloads the function above to accept an array instead of two integers.
    public void placePiece(piece piecePlacing, int[] newPosition) {
        placePiece(piecePlacing, newPosition[0], newPosition[1]);
    }

    // Moves a piece to a new position and removes itself from the old position.
    // If a pawn reaches the last row it is promoted to a queen.
    // (Used by the computer and by the move checking simulations, which always assume a queen.)
    public void movePiece(player defendingPlayer, piece piecePlacing, int newRow, int newCol) {
        movePiece(defendingPlayer, piecePlacing, newRow, newCol, "queen");
    }

    // Moves a piece to a new position and removes itself from the old position.
    // If the move is a pawn reaching the last row, the pawn is turned into promotionChoice
    // ("queen", "rook", "bishop" or "knight", see createPromotionPiece).
    public void movePiece(player defendingPlayer, piece piecePlacing, int newRow, int newCol, String promotionChoice) {
        boolean promoting = isPromotionMove(piecePlacing, newRow);

        int[] piecePosition = piecePlacing.getPosition();
        int pieceRow = piecePosition[0];
        int pieceCol = piecePosition[1];

        piece capturedPiece = boardState[newRow - 1][newCol - 1]; // null if the square is empty

        if (defendingPlayer.getPieces().contains(boardState[newRow - 1][newCol - 1])) {
            defendingPlayer.getPieces().remove(boardState[newRow - 1][newCol - 1]);
        }

        // If you move a pawn 2, allow it to be taken by en passant next turn
        if (piecePlacing instanceof pawn) {
            if (Math.abs(newRow - pieceRow) == 2) {
                pawn pawnPlacing = (pawn) piecePlacing;
                pawnPlacing.setAllowEnPassant(true);
            }
        }

        // If the last moved piece was a pawn, remove the ability to take via en passant for future turns
        if (lastMovedPiece instanceof pawn) {
            pawn lastPawn = (pawn) lastMovedPiece;
            lastPawn.setAllowEnPassant(false);
        }

        // If the pawn moved one square diagonally to an empty square, next to the enemy pawn that just moved, it was an en passant.
        // Checking all of this (not just "diagonal to an empty square") so pawns with effects like Knight Blood
        // do not set it off by accident.
        boolean isEnPassant = piecePlacing instanceof pawn
                && lastMovedPiece instanceof pawn
                && lastMovedPiece.pieceIsWhite() != piecePlacing.pieceIsWhite()
                && Math.abs(newCol - pieceCol) == 1
                && Math.abs(newRow - pieceRow) == 1
                && getPiece(newRow, newCol) == null
                && getPiece(pieceRow, newCol) == lastMovedPiece;

        if (isEnPassant) {
            capturedPiece = lastMovedPiece; // So the captured pawn's effects (e.g. Explosive) still go off.

            int directionalScalar;

            if (piecePlacing.pieceIsWhite() == true) {directionalScalar=-1;}
            else {directionalScalar=1;}

            defendingPlayer.getPieces().remove(boardState[newRow + 1 * directionalScalar - 1][newCol - 1]);
            boardState[newRow + 1 * directionalScalar - 1][newCol - 1] = null;
        }

        placePiece(piecePlacing, newRow, newCol);
        piecePlacing.setPosition(newRow, newCol);
        piecePlacing.moved();
        lastMovedPiece = piecePlacing;

        if (piecePlacing.pieceIsWhite()) {lastMovedByWhite = piecePlacing;}
        else {lastMovedByBlack = piecePlacing;}

        boardState[pieceRow - 1][pieceCol - 1] = null;

        // Letting the pieces' effects react to the capture (see the effects folder).
        // Copies of the effect lists are looped over in case an effect changes them.
        if (capturedPiece != null) {
            player movingPlayer = defendingPlayer.getOpponent();

            for (pieceEffect effect : new ArrayList<pieceEffect>(piecePlacing.getEffects())) {
                effect.onCapture(piecePlacing, capturedPiece, piecePosition, this, movingPlayer);
            }

            for (pieceEffect effect : new ArrayList<pieceEffect>(capturedPiece.getEffects())) {
                effect.onCaptured(capturedPiece, piecePlacing, this, defendingPlayer, movingPlayer);
            }
        }

        // The moving piece belongs to the defending player's opponent.
        // Promoting after the effects, and only if the pawn is still on the board (an Explosive piece can destroy it).
        if (promoting && getPiece(newRow, newCol) == piecePlacing) {
            promotePawn(defendingPlayer.getOpponent(), piecePlacing, promotionChoice);
        }
    }

    // Removes the piece at the given position from the board and from the piece lists of the passed players.
    // Any of the players can be null. Used by effects that remove pieces (e.g. Explosive).
    public void removePiece(int row, int col, player... owners) {
        piece pieceRemoving = getPiece(row, col);

        if (pieceRemoving == null) {return;}

        boardState[row - 1][col - 1] = null;

        for (player owner : owners) {
            if (owner != null) {
                owner.getPieces().removeIf(pieceChecking -> pieceChecking == pieceRemoving);
            }
        }
    }

    // Returns the last piece the passed side moved, or null if they have not moved yet.
    public piece getLastMovedPiece(boolean forWhite) {
        if (forWhite) {return lastMovedByWhite;}
        return lastMovedByBlack;
    }

    // Overloads the function above to accept an array instead of two integers.
    public void movePiece(player defendingPlayer, piece piecePlacing, int[] newPosition) {
        movePiece(defendingPlayer, piecePlacing, newPosition[0], newPosition[1]);
    }

    // Overloads the function above to accept an array instead of two integers.
    public void movePiece(player defendingPlayer, piece piecePlacing, int[] newPosition, String promotionChoice) {
        movePiece(defendingPlayer, piecePlacing, newPosition[0], newPosition[1], promotionChoice);
    }

    // Returns true if moving the passed piece to the passed row would promote it.
    // This happens when a pawn reaches the far row (the top row for white, the bottom row for black).
    public boolean isPromotionMove(piece pieceMoving, int newRow) {
        if (pieceMoving instanceof pawn == false) {
            return false;
        }

        if (pieceMoving.pieceIsWhite()) {return newRow == boardSize;}
        return newRow == 1;
    }

    // Overloads the function above to accept an array.
    public boolean isPromotionMove(piece pieceMoving, int[] newPosition) {
        return isPromotionMove(pieceMoving, newPosition[0]);
    }

    // Replaces a pawn with a new piece of the chosen type, on the board and in its owner's list of pieces.
    // If owner is null (a player that was never connected to an opponent) only the board is changed.
    private void promotePawn(player owner, piece pawnPromoting, String promotionChoice) {
        int[] position = pawnPromoting.getPosition();
        piece promotedPiece = createPromotionPiece(promotionChoice, pawnPromoting.pieceIsWhite(), position[0], position[1]);

        // The new piece counts as having moved, so a promoted rook can not be used to castle.
        promotedPiece.moved();

        // The new piece keeps the pawn's effects.
        for (pieceEffect effect : pawnPromoting.getEffects()) {
            promotedPiece.addEffect(effect);
        }

        placePiece(promotedPiece, position);
        lastMovedPiece = promotedPiece;

        if (promotedPiece.pieceIsWhite()) {lastMovedByWhite = promotedPiece;}
        else {lastMovedByBlack = promotedPiece;}

        if (owner != null) {
            int listIndex = owner.getPieces().indexOf(pawnPromoting);

            if (listIndex >= 0) {
                owner.getPieces().set(listIndex, promotedPiece);
            }
            else {
                owner.addPiece(promotedPiece);
            }
        }
    }

    // Builds the piece a pawn promotes into. Anything not recognised becomes a queen.
    public static piece createPromotionPiece(String promotionChoice, boolean isWhite, int row, int col) {
        if ("rook".equals(promotionChoice)) {return new rook(isWhite, row, col);}
        if ("bishop".equals(promotionChoice)) {return new bishop(isWhite, row, col);}
        if ("knight".equals(promotionChoice)) {return new knight(isWhite, row, col);}
        return new queen(isWhite, row, col);
    }

    // Places a piece on the board and assigns it to the given player.
    public void spawnPiece(piece pieceSpawning, player owner, int rowPlacing, int colPlacing) {
        owner.addPiece(pieceSpawning);
        pieceSpawning.setColor(owner.controlsWhite());

        if (pieceSpawning instanceof king) {
            king kingSpawning = (king) pieceSpawning;
            kingSpawning.setOwner(owner);
        }

        placePiece(pieceSpawning, rowPlacing, colPlacing);
    }

    // Overloads the function above to accept an array instead of two integers.
    public void spawnPiece(piece pieceSpawning, player owner, int[] positionPlacing) {
        spawnPiece(pieceSpawning, owner, positionPlacing[0], positionPlacing[1]);
    }

    // Returns the piece at the given position
    public piece getPiece(int rowAccessing, int colAccessing) {
        return boardState[rowAccessing - 1][colAccessing - 1];
    }

    // Overloads the function above to accept an array
    public piece getPiece(int[] positionAccessing) {
        return getPiece(positionAccessing[0], positionAccessing[1]);
    }

    public int getBoardSize() {return boardSize;}
}