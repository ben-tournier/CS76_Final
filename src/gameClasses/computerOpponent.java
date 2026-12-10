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

    // Picks a move and makes it. Does nothing if it is not the computer's turn, or while the game is paused.
    public void takeTurn() {
        if (currentGame.isPlayersTurn(controlledPlayer) == false || currentGame.isPaused()) {
            return;
        }

        int[][] chosenMove = chooseMove();
        board gameBoard = currentGame.getBoard();

        // If the computer has nothing it can move the game ends.
        // In check with no moves is checkmate, so the person wins. Otherwise it is a draw (stalemate).
        if (chosenMove == null) {
            String computerName = currentGame.getColorName(controlledPlayer);

            if (gameBoard.playerIsInCheck(opponentPlayer, controlledPlayer)) {
                currentGame.endGame(computerName + " has no moves left. " + currentGame.getColorName(opponentPlayer) + " wins!", opponentPlayer);
            }
            else {
                currentGame.endGame(computerName + " has no moves left. It's a draw!");
            }
            return;
        }

        piece pieceMoving = gameBoard.getPiece(chosenMove[0]);

        currentGame.makeMove(pieceMoving, chosenMove[1]);
    }

    // Returns the move the computer wants to make as {starting position, ending position}.
    // Returns null if there are no moves.
    public int[][] chooseMove() {
        board gameBoard = currentGame.getBoard();

        ArrayList<int[][]> bestMoves = new ArrayList<int[][]>();
        int bestMoveScore = -1000;

        // Iterating through each of the computer's pieces.
        for (piece pieceChecking : controlledPlayer.getPieces()) {
            int[] startingPosition = pieceChecking.getPosition();

            // Skipping pieces that are no longer on the board at their position (e.g. ones that were captured).
            if (gameBoard.getPiece(startingPosition) != pieceChecking) {
                continue;
            }

            // Iterating through the tiles the piece can see.
            for (int[] endingPosition : pieceChecking.getVisibleTiles(gameBoard)) {
                board clonedBoardDepth1 = gameBoard.copyBoard();
                piece clonedPieceDepth1 = clonedBoardDepth1.getPiece(startingPosition);

                player clonedControlledPlayerDepth1 = controlledPlayer.copyPlayer();
                player clonedOpponentPlayerDepth1 = opponentPlayer.copyPlayer();

                clonedControlledPlayerDepth1.connectOpponent(clonedOpponentPlayerDepth1);
                clonedOpponentPlayerDepth1.connectOpponent(clonedControlledPlayerDepth1);

                clonedControlledPlayerDepth1.getPieces(clonedBoardDepth1.getBoardState());
                clonedOpponentPlayerDepth1.getPieces(clonedBoardDepth1.getBoardState());

                clonedBoardDepth1.movePiece(clonedOpponentPlayerDepth1, clonedPieceDepth1, endingPosition);
                if (clonedBoardDepth1.playerIsInCheck(clonedOpponentPlayerDepth1, clonedControlledPlayerDepth1) == true) {
                    continue;
                }
                
                int worstOutcome = 1000;

                // If the bot sees a move that checkmates the opponent, break the search and return that move.
                // Checkmate requires check, so only run the expensive isGameOver search when the opponent is in check.
                // This also keeps a stalemate (no moves, but not in check) from being treated as a win.
                if (clonedBoardDepth1.playerIsInCheck(clonedControlledPlayerDepth1, clonedOpponentPlayerDepth1)
                        && clonedBoardDepth1.isGameOver(clonedControlledPlayerDepth1, clonedOpponentPlayerDepth1)) {
                    return new int[][] {startingPosition, endingPosition};
                }

                // Tracks whether the opponent has at least one legal reply (if not, the move is a stalemate).
                boolean opponentHasLegalReply = false;

                // Iterate through each of the opponent's moves to find the best they could make (worst case scenario)
                for (piece opponentPiece : clonedOpponentPlayerDepth1.getPieces()) {
                    for (int[] potentialDestination : opponentPiece.getVisibleTiles(clonedBoardDepth1)) {
                        board clonedBoardDepth2 = clonedBoardDepth1.copyBoard();
                        piece clonedPieceDepth2 = clonedBoardDepth2.getPiece(opponentPiece.getPosition());

                        player clonedControlledPlayerDepth2 = clonedControlledPlayerDepth1.copyPlayer();
                        player clonedOpponentPlayerDepth2 = clonedOpponentPlayerDepth1.copyPlayer();

                        clonedControlledPlayerDepth2.connectOpponent(clonedOpponentPlayerDepth2);
                        clonedOpponentPlayerDepth2.connectOpponent(clonedControlledPlayerDepth2);

                        clonedControlledPlayerDepth2.getPieces(clonedBoardDepth2.getBoardState());
                        clonedOpponentPlayerDepth2.getPieces(clonedBoardDepth2.getBoardState());

                        clonedBoardDepth2.movePiece(clonedControlledPlayerDepth2, clonedPieceDepth2, potentialDestination);

                        // Skipping replies that would leave the opponent's own king in check, since they are not legal.
                        if (clonedBoardDepth2.playerIsInCheck(clonedControlledPlayerDepth2, clonedOpponentPlayerDepth2)) {
                            continue;
                        }

                        opponentHasLegalReply = true;

                        // If the opponent could respond with a move that is checkmate, set the worst score to -999.
                        // Only checking for checkmate when the computer is actually in check, for speed and so stalemate is not counted as a loss.
                        if (clonedBoardDepth2.playerIsInCheck(clonedOpponentPlayerDepth2, clonedControlledPlayerDepth2)
                                && clonedBoardDepth2.isGameOver(clonedOpponentPlayerDepth2, clonedControlledPlayerDepth2)) {
                            worstOutcome = -999;
                        }

                        else {
                            int outcomeScore = clonedControlledPlayerDepth2.getBoardValue() - clonedOpponentPlayerDepth2.getBoardValue();
                            if (outcomeScore < worstOutcome) {
                                worstOutcome = outcomeScore;
                            }
                        }

                    }
                }

                // If the opponent has no legal reply and was not checkmated above, the move causes a stalemate (a draw), so score it as even.
                if (opponentHasLegalReply == false) {
                    worstOutcome = 0;
                }

                // System.out.println("Moving" + clonedPiece + " at " + startingPosition[0] + ", " + startingPosition[1] + " to " + endingPosition[0] + ", " + endingPosition[1] + " gives value of " + moveScore);
                if (worstOutcome > bestMoveScore) {
                    bestMoves.clear();
                    bestMoves.add(new int[][] {startingPosition, endingPosition});

                    bestMoveScore = worstOutcome;
                }

                else if (worstOutcome == bestMoveScore) {
                    bestMoves.add(new int[][] {startingPosition, endingPosition});
                }
            }
        }

        int totalBestMoves = bestMoves.size();
        int moveChoosing = Math.max((int) (Math.random() * totalBestMoves), 0);
        return bestMoves.get(moveChoosing);
    }
}
