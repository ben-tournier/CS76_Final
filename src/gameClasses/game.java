package gameClasses;

import java.util.ArrayList;

import gameClasses.pieces.piece;
import gameClasses.pieces.king;
import gameClasses.effects.effectList;
import gameClasses.effects.pieceEffect;

// Holds everything that is shared between the board windows:
//     The board, both players, whose turn it is, and if the game is over.
// Every window looks at the same game object, so they always agree on whose turn it is.
// This class never rearranges the board array, it only calls the board's own methods.
public class game {
    private board gameBoard;
    private player whitePlayer;
    private player blackPlayer;
    private player currentPlayer;

    private boolean gameIsOver = false;

    // The player who won, or null while the game is going or if it ended in a draw.
    private player winner = null;

    // True while the pause menu is open. The clock stops and the computer waits until the game is unpaused.
    private boolean gamePaused = false;

    // The chess clock, or null when the game is not timed (picked on the options screen).
    private chessClock clock = null;

    // When true, each player can only see the squares their pieces can move to (see fogOfWar).
    private boolean fogOfWarEnabled = false;

    // When true, in Random Effects games each player can only see the effects on their own pieces.
    private boolean opponentEffectsHidden = false;
    private String statusMessage = "White moves first";

    // Remembers if each side had a king when the game started.
    // Used so a side with no king (like in a test setup) does not instantly lose.
    private boolean whiteStartedWithKing;
    private boolean blackStartedWithKing;

    // Random Effects games where the players choose their pieces: the effects each player still has to place.
    // Nobody can move until both lists are empty. Both lists are empty in every other game.
    private ArrayList<pieceEffect> whiteEffectsToPlace = new ArrayList<pieceEffect>();
    private ArrayList<pieceEffect> blackEffectsToPlace = new ArrayList<pieceEffect>();

    // Code to run every time the game changes (e.g. each window redrawing itself).
    private ArrayList<Runnable> changeListeners = new ArrayList<Runnable>();

    // The two players can be passed in either order, the constructor sorts out which is white.
    public game(board gameBoard, player firstPlayer, player secondPlayer) {
        this.gameBoard = gameBoard;

        if (firstPlayer.controlsWhite()) {
            whitePlayer = firstPlayer;
            blackPlayer = secondPlayer;
        }
        else {
            whitePlayer = secondPlayer;
            blackPlayer = firstPlayer;
        }

        // White always moves first.
        currentPlayer = whitePlayer;

        whiteStartedWithKing = kingIsOnBoard(true);
        blackStartedWithKing = kingIsOnBoard(false);

        checkEffectsReady();
    }

    public board getBoard() {return gameBoard;}
    public player getWhitePlayer() {return whitePlayer;}
    public player getBlackPlayer() {return blackPlayer;}
    public player getCurrentPlayer() {return currentPlayer;}
    public boolean isOver() {return gameIsOver;}
    public player getWinner() {return winner;}

    public boolean isPaused() {return gamePaused;}
    public chessClock getClock() {return clock;}
    public void setClock(chessClock newClock) {clock = newClock;}

    // Pauses or unpauses the game.
    // Unpausing tells every window to redraw, which also lets the computer take its turn if it was waiting.
    public void setPaused(boolean paused) {
        gamePaused = paused;

        if (paused == false) {
            notifyListeners();
        }
    }

    // Takes the passed amount of time (in milliseconds) off the clock of the player whose turn it is.
    // If they run out of time, the other player wins.
    // The clock does not run while the game is paused, over, or while effects are still being placed.
    public void tickClock(long milliseconds) {
        if (clock == null || gameIsOver || gamePaused || isPlacingEffects()) {
            return;
        }

        if (clock.useTime(currentPlayer.controlsWhite(), milliseconds)) {
            player opponent = getOpponent(currentPlayer);
            endGame(getColorName(currentPlayer) + " ran out of time. " + getColorName(opponent) + " wins!", opponent);
        }
    }
    public String getStatusMessage() {return statusMessage;}

    public boolean isFogOfWar() {return fogOfWarEnabled;}
    public void setFogOfWar(boolean enabled) {fogOfWarEnabled = enabled;}

    public boolean isOpponentEffectsHidden() {return opponentEffectsHidden;}
    public void setOpponentEffectsHidden(boolean hidden) {opponentEffectsHidden = hidden;}

    // Returns true if it is the passed player's turn and the game is still going.
    // Nobody can move while effects are still being placed.
    public boolean isPlayersTurn(player playerChecking) {
        return gameIsOver == false && isPlacingEffects() == false && currentPlayer == playerChecking;
    }

    // The messages shown once every effect is on the board.
    private static final String EFFECTS_READY_MESSAGE = "White moves first. Hover over a piece with a purple dot to see its effect";
    private static final String HIDDEN_EFFECTS_READY_MESSAGE = "White moves first. Hover over a purple dot to see your effect. The opponent's are hidden";

    // Gives the passed player effects to place on their own pieces before the game starts.
    public void setEffectsToPlace(player placingPlayer, ArrayList<pieceEffect> effects) {
        getEffectsToPlace(placingPlayer).clear();
        getEffectsToPlace(placingPlayer).addAll(effects);
        skipUnplaceableEffects(placingPlayer);
    }

    // Removes effects from the front of the player's list while none of their pieces can take them.
    // e.g. asking for more Pacifists than the player has pieces (other than the king) would otherwise leave them stuck.
    private void skipUnplaceableEffects(player placingPlayer) {
        ArrayList<pieceEffect> effectsToPlace = getEffectsToPlace(placingPlayer);

        while (effectsToPlace.size() > 0 && effectList.hasPieceForEffect(placingPlayer, effectsToPlace.get(0)) == false) {
            effectsToPlace.remove(0);
        }
    }

    // Returns the list of effects the passed player still has to place.
    private ArrayList<pieceEffect> getEffectsToPlace(player placingPlayer) {
        if (placingPlayer.controlsWhite()) {return whiteEffectsToPlace;}
        return blackEffectsToPlace;
    }

    // Returns the next effect the passed player has to place, or null if they are done.
    public pieceEffect getNextEffectToPlace(player placingPlayer) {
        ArrayList<pieceEffect> effectsToPlace = getEffectsToPlace(placingPlayer);

        if (effectsToPlace.size() == 0) {return null;}
        return effectsToPlace.get(0);
    }

    // Returns how many effects the passed player still has to place.
    public int getEffectsLeftToPlace(player placingPlayer) {return getEffectsToPlace(placingPlayer).size();}

    // In Random Effects games, once every effect is on the board, tells the players how to find out what the effects are.
    public void checkEffectsReady() {
        if (isPlacingEffects() == false && anyPieceHasEffects()) {

            if (opponentEffectsHidden) {
                statusMessage = HIDDEN_EFFECTS_READY_MESSAGE;
            }
            else {
                statusMessage = EFFECTS_READY_MESSAGE;
            }
        }
    }

    // Returns true if it is the passed player's turn to place effects, when the players take turns placing them.
    // White places all of theirs first, then black. Only used when the boards are covered between turns (see FogTurnHandoff),
    // otherwise both players place their effects at the same time.
    public boolean isPlacingTurn(player playerChecking) {
        if (getEffectsLeftToPlace(playerChecking) == 0) {return false;}
        if (playerChecking.controlsWhite()) {return true;}

        return whiteEffectsToPlace.size() == 0;
    }

    // Returns true if either player still has effects to place.
    public boolean isPlacingEffects() {
        return whiteEffectsToPlace.size() > 0 || blackEffectsToPlace.size() > 0;
    }

    // Gives the passed player's next effect to the passed piece.
    // Returns false (and does nothing) if the piece is not theirs or the effect cannot go on it.
    public boolean placeEffect(player placingPlayer, piece pieceChoosing) {
        pieceEffect effect = getNextEffectToPlace(placingPlayer);

        if (effect == null || pieceChoosing.pieceIsWhite() != placingPlayer.controlsWhite()) {
            return false;
        }

        if (effectList.canGiveEffect(pieceChoosing, effect) == false) {
            return false;
        }

        pieceChoosing.addEffect(effect.copyEffect());
        getEffectsToPlace(placingPlayer).remove(0);
        skipUnplaceableEffects(placingPlayer);

        checkEffectsReady();
        notifyListeners();
        return true;
    }

    // Returns the player on the other side of the passed player.
    public player getOpponent(player playerChecking) {
        if (playerChecking == whitePlayer) {return blackPlayer;}
        return whitePlayer;
    }

    // Returns "White" or "Black" for the passed player.
    public String getColorName(player playerNaming) {
        if (playerNaming.controlsWhite()) {return "White";}
        return "Black";
    }

    // Returns "White" or "Black" for whoever's turn it is.
    public String getTurnName() {return getColorName(currentPlayer);}

    // Adds code that will run every time a move is made or the game ends.
    public void addChangeListener(Runnable listener) {changeListeners.add(listener);}

    // Moves a piece for the current player, then hands the turn to the other player.
    // The windows call this instead of moving pieces on the board themselves.
    // If the move promotes a pawn, it becomes a queen (see the version below to pick another piece).
    public void makeMove(piece pieceMoving, int[] newPosition) {
        makeMove(pieceMoving, newPosition, "queen");
    }

    // Same as above, but if the move is a pawn reaching the last row it is promoted to promotionChoice
    // ("queen", "rook", "bishop" or "knight"). promotionChoice is ignored for any other move.
    public void makeMove(piece pieceMoving, int[] newPosition, String promotionChoice) {
        if (gameIsOver) {
            return;
        }

        player movingPlayer = currentPlayer;
        player waitingPlayer = getOpponent(movingPlayer);

        boolean promoting = gameBoard.isPromotionMove(pieceMoving, newPosition);

        gameBoard.movePiece(waitingPlayer, pieceMoving, newPosition, promotionChoice);
        // In Fog of War the message leaves out the square so it does not reveal where the opponent went.
        if (fogOfWarEnabled) {
            statusMessage = getColorName(movingPlayer) + " moved";
        }
        else {
            statusMessage = getColorName(movingPlayer) + " moved to " + getSquareName(newPosition);

            if (promoting && gameBoard.getPiece(newPosition) != null && gameBoard.getPiece(newPosition) != pieceMoving) {
                statusMessage += " and promoted to a " + gameBoard.getPiece(newPosition);
            }
        }

        endTurn(movingPlayer, waitingPlayer);
    }

    public void performCastle(piece kingMoving, int[] newPosition) {
        if (gameIsOver) {
            return;
        }

        player movingPlayer = currentPlayer;
        player waitingPlayer = getOpponent(movingPlayer);
        piece pieceCastling;

        int kingRow = newPosition[0];
        int newKingCol = newPosition[1];
        int newOtherCol;

        gameBoard.movePiece(waitingPlayer, kingMoving, newPosition);

        if (newKingCol - 1 < gameBoard.getBoardSize() - newKingCol) {
            pieceCastling = gameBoard.getPiece(kingRow, 1);
            newOtherCol = newKingCol + 1;
        }

        else {
            pieceCastling = gameBoard.getPiece(kingRow, gameBoard.getBoardSize());
            newOtherCol = newKingCol - 1;
        }

        gameBoard.movePiece(waitingPlayer, pieceCastling, kingRow, newOtherCol);

        statusMessage = getColorName(movingPlayer) + " castled to " + getSquareName(newPosition);

        endTurn(movingPlayer, waitingPlayer);

    }

    // Ends the game with the passed message and no winner (a draw).
    public void endGame(String message) {
        endGame(message, null);
    }

    // Ends the game with the passed message. winningPlayer is the player who won, or null for a draw.
    public void endGame(String message, player winningPlayer) {
        gameIsOver = true;
        winner = winningPlayer;
        statusMessage = message;
        notifyListeners();
    }

    // Swaps whose turn it is, then checks if the player whose turn it now is has lost or is in check.
    private void endTurn(player movingPlayer, player waitingPlayer) {
        currentPlayer = waitingPlayer;

        boolean waitingPlayerIsWhite = waitingPlayer.controlsWhite();
        boolean waitingPlayerStartedWithKing = (waitingPlayerIsWhite && whiteStartedWithKing) || (!waitingPlayerIsWhite && blackStartedWithKing);

        // If the waiting player's king was captured the moving player wins.
        if (waitingPlayerStartedWithKing && kingIsOnBoard(waitingPlayerIsWhite) == false) {
            endGame(getColorName(movingPlayer) + " captured the king. " + getColorName(movingPlayer) + " wins!", movingPlayer);
            return;
        }

        // Check and checkmate can only be looked for if the waiting player has a king.
        if (kingIsOnBoard(waitingPlayerIsWhite)) {

            if (gameBoard.playerIsInCheck(movingPlayer, waitingPlayer)) {

                if (gameBoard.isGameOver(movingPlayer, waitingPlayer)) {
                    endGame("Checkmate! " + getColorName(movingPlayer) + " wins!", movingPlayer);
                    return;
                }

                statusMessage += ". " + getColorName(waitingPlayer) + " is in check!";
            }
        }

        notifyListeners();
    }

    // Runs all the code added with addChangeListener.
    private void notifyListeners() {
        for (Runnable listener : changeListeners) {
            listener.run();
        }
    }

    // Returns the position of the current player's king if it is in check, or null if it is not.
    // Only the player whose turn it is can be in check, since a player cannot end their turn in check.
    // After checkmate the losing player is still the current player, so their king is returned.
    public int[] getCheckedKingPosition() {
        player defendingPlayer = currentPlayer;
        player attackingPlayer = getOpponent(defendingPlayer);

        if (kingIsOnBoard(defendingPlayer.controlsWhite()) == false) {
            return null;
        }

        if (gameBoard.playerIsInCheck(attackingPlayer, defendingPlayer) == false) {
            return null;
        }

        for (piece[] boardRow : gameBoard.getBoardState()) {
            for (piece tile : boardRow) {

                if (tile instanceof king && tile.pieceIsWhite() == defendingPlayer.controlsWhite()) {
                    return tile.getPosition();
                }
            }
        }

        return null;
    }

    // Returns true if a king of the passed color is anywhere on the board.
    // Looks at the board itself rather than the player's list of pieces.
    private boolean kingIsOnBoard(boolean kingIsWhite) {
        piece[][] boardState = gameBoard.getBoardState();

        for (piece[] boardRow : boardState) {
            for (piece tile : boardRow) {

                if (tile instanceof king && tile.pieceIsWhite() == kingIsWhite) {
                    return true;
                }
            }
        }

        return false;
    }

    // Returns true if any piece on the board has an effect (see the effects folder).
    private boolean anyPieceHasEffects() {
        for (piece[] boardRow : gameBoard.getBoardState()) {
            for (piece tile : boardRow) {

                if (tile != null && tile.hasEffects()) {
                    return true;
                }
            }
        }

        return false;
    }

    // Converts a position to chess notation, e.g. {1, 1} -> "a1".
    private String getSquareName(int[] position) {
        char file = (char) ('a' + position[1] - 1);
        return "" + file + position[0];
    }

    // private player getCurrentPlayer() {return currentPlayer;}
}
