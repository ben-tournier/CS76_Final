package gameClasses;

import gameClasses.pieces.piece;
import java.util.ArrayList;

// A simple automated opponent that controls one of the players in a game.
// Currently it captures a piece if it can, otherwise it makes a random move.
// It does not need its own window, it moves by calling game.makeMove like a person would.
public class computerOpponent {
    private game currentGame;
    private player controlledPlayer;
    private player opponentPlayer;

    public computerOpponent(game currentGame, player controlledPlayer, player opponentPlayer) {
        this.currentGame = currentGame;
        this.controlledPlayer = controlledPlayer;
        this.opponentPlayer = opponentPlayer;
    }

    // Returns true if this computer is in charge of the passed player.
    public boolean controls(player playerChecking) {return playerChecking == controlledPlayer;}

    // Picks a move and makes it. Does nothing if it is not the computer's turn.
    public void takeTurn() {
        if (currentGame.isPlayersTurn(controlledPlayer) == false) {
            return;
        }

        int[][] chosenMove = chooseMove();

        // If the computer has nothing it can move the game ends.
        if (chosenMove == null) {
            currentGame.endGame(currentGame.getColorName(controlledPlayer) + " has no moves left. Game over!");
            return;
        }

        board gameBoard = currentGame.getBoard();
        piece pieceMoving = gameBoard.getPiece(chosenMove[0]);

        currentGame.makeMove(pieceMoving, chosenMove[1]);
    }

    // Returns the move the computer wants to make as {starting position, ending position}.
    // Returns null if there are no moves.
    public int[][] chooseMove() {
        board gameBoard = currentGame.getBoard();

        ArrayList<int[][]> bestMoves = new ArrayList<int[][]>();
        int bestMoveScore = -999;

        // Iterating through each of the computer's pieces.
        for (piece pieceChecking : controlledPlayer.getPieces()) {
            int[] startingPosition = pieceChecking.getPosition();

            // Skipping pieces that are no longer on the board at their position (e.g. ones that were captured).
            if (gameBoard.getPiece(startingPosition) != pieceChecking) {
                continue;
            }

            // Iterating through the tiles the piece can see.
            for (int[] endingPosition : pieceChecking.getVisibleTiles(gameBoard)) {
                board clonedBoard = gameBoard.copyBoard();
                piece clonedPiece = clonedBoard.getPiece(startingPosition);

                player clonedControlledPlayer = controlledPlayer.copyPlayer();
                player clonedOpponentPlayer = opponentPlayer.copyPlayer();

                clonedControlledPlayer.connectOpponent(clonedOpponentPlayer);
                clonedOpponentPlayer.connectOpponent(clonedControlledPlayer);

                clonedControlledPlayer.getPieces(clonedBoard.getBoardState());
                clonedOpponentPlayer.getPieces(clonedBoard.getBoardState());

                clonedBoard.movePiece(clonedOpponentPlayer, clonedPiece, endingPosition);
                if (clonedBoard.playerIsInCheck(clonedOpponentPlayer, clonedControlledPlayer)) {
                    continue;
                }
                else {
                    int moveScore = clonedControlledPlayer.getBoardValue() - clonedOpponentPlayer.getBoardValue();
                    // System.out.println("Moving" + clonedPiece + " at " + startingPosition[0] + ", " + startingPosition[1] + " to " + endingPosition[0] + ", " + endingPosition[1] + " gives value of " + moveScore);
                    if (moveScore > bestMoveScore) {
                        bestMoves.clear();
                        bestMoves.add(new int[][] {startingPosition, endingPosition});

                        bestMoveScore = moveScore;
                    }

                    else if (moveScore == bestMoveScore) {
                        bestMoves.add(new int[][] {startingPosition, endingPosition});
                    }
                }
            }
        }

        int totalBestMoves = bestMoves.size();
        int moveChoosing = Math.max((int) (Math.random() * totalBestMoves) - 1, 0);
        return bestMoves.get(moveChoosing);
    }
}
