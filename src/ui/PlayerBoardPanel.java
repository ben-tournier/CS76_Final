package ui;

import java.util.ArrayList;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;

import gameClasses.board;
import gameClasses.fogOfWar;
import gameClasses.game;
import gameClasses.player;
import gameClasses.pieces.piece;
import gameClasses.pieces.king;
import gameClasses.effects.pieceEffect;

// A board drawn from one player's point of view, so their pieces are at the bottom of the screen.
// Works like BoardPanel, but:
//     It only lets its own player move, and only on their turn.
//     It can be flipped for the black player.
//     It moves pieces through the shared game object, so every window stays in sync.
// Flipping only changes the order the squares are drawn in, the board array is never changed.
public class PlayerBoardPanel extends JPanel {
    private SquareButton[][] squares;
    private StatusPanel statusPanel;
    private game currentGame;
    private board connectedBoard;
    private player owner; // The player using this window.
    private SquareButton selected; // null when nothing is selected
    private ArrayList<int[]> moveableTiles = new ArrayList<int[]>(); // Tiles the selected piece can move to.

    // Two player Fog of War (or hidden effects): decides when this board is uncovered and shows the Start Turn / End Turn prompts.
    // null in every other mode, where the board is always shown.
    private FogTurnHandoff handoff;

    // The prompts for two player Fog of War or hidden effects (null in every other mode).
    // GameLauncher places them in the window: the banner above the board and the card over the board.
    private FogPromptBanner promptBanner;
    private FogCoverCard coverCard;

    // Random Effects games where the players choose their pieces: shows the effect being placed under the mouse.
    // It is only added to the window the first time the mouse moves over the board (see moveCursorLabel).
    private EffectCursorLabel cursorLabel = new EffectCursorLabel();

    // flipped should be true for the black player, so black's pieces show at the bottom.
    public PlayerBoardPanel(StatusPanel statusPanel, game currentGame, player owner, boolean flipped) {
        this(statusPanel, currentGame, owner, flipped, null);
    }

    // handoff should be the same object for both windows in two player Fog of War or hidden effects, and null otherwise.
    public PlayerBoardPanel(StatusPanel statusPanel, game currentGame, player owner, boolean flipped, FogTurnHandoff handoff) {
        this.statusPanel = statusPanel;
        this.currentGame = currentGame;
        this.owner = owner;
        this.handoff = handoff;

        int size = currentGame.getBoard().getBoardState().length;
        squares = new SquareButton[size][size];
        setLayout(new GridLayout(size, size));

        // Shrinking the squares on big boards so two windows still fit side by side on screen.
        // An 8x8 board keeps the normal 70px squares.
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int maxBoardPixels = Math.min(screenSize.width / 2 - 40, screenSize.height - 150);
        int squarePixels = Math.min(SquareButton.DEFAULT_PIXEL_SIZE, maxBoardPixels / size);

        // GridLayout fills top-left to bottom-right, so the order squares are added decides which way the board faces.
        //     Not flipped (white): row 8 at the top, column 1 (a-file) on the left.
        //     Flipped (black): row 1 at the top, column 8 (h-file) on the left.
        // Each square still stores its real row and column, so the rest of the code does not care which way it faces.
        for (int screenRow = 0; screenRow < size; screenRow++) {
            for (int screenCol = 0; screenCol < size; screenCol++) {

                int row;
                int col;

                if (flipped) {
                    row = screenRow + 1;
                    col = size - screenCol;
                }
                else {
                    row = size - screenRow;
                    col = screenCol + 1;
                }

                SquareButton square = new SquareButton(row, col, squarePixels);
                square.addActionListener(e -> handleSquareClick(square));

                // Making the effect label follow the mouse while effects are being placed.
                square.addMouseMotionListener(new MouseAdapter() {
                    @Override
                    public void mouseMoved(MouseEvent event) {moveCursorLabel(square, event.getPoint());}
                });
                square.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseExited(MouseEvent event) {cursorLabel.setMousePoint(null);}
                });
                squares[row - 1][col - 1] = square; // Converting the position to an index.
                add(square);
            }
        }

        // Every time the game changes, redraw this board.
        currentGame.addChangeListener(this::refreshBoard);

        // When the boards take turns being covered, also redraw whenever a player starts or ends their turn.
        if (handoff != null) {
            handoff.addChangeListener(this::refreshBoard);
            promptBanner = new FogPromptBanner();
            coverCard = new FogCoverCard();
        }
    }

    // The banner and card for two player Fog of War or hidden effects, or null in other modes.
    public FogPromptBanner getPromptBanner() {return promptBanner;}
    public FogCoverCard getCoverCard() {return coverCard;}

    // Redraws every square from the board and updates the status bar.
    // Empty squares are cleared so pieces that moved or were captured disappear.
    public void refreshBoard() {
        clearSelection();

        piece[][] boardState = currentGame.getBoard().getBoardState();

        // The king of the player whose turn it is, if they are in check (null otherwise).
        int[] checkedKingPosition = currentGame.getCheckedKingPosition();

        // Working out what this player is allowed to see.
        //     The whole board is covered while it is not this player's turn, when the boards take turns being covered.
        //     In Fog of War only the squares their pieces can reach are shown.
        // Once the game is over the fog is lifted so both players can see the final board.
        boolean[][] visibleSquares = null; // null means everything is visible
        boolean hideEverything = false;

        if (currentGame.isOver() == false) {
            if (handoff != null && handoff.isRevealedTo(owner) == false) {
                hideEverything = true;
            }
            else if (currentGame.isFogOfWar()) {
                visibleSquares = fogOfWar.getVisibleSquares(currentGame.getBoard(), owner.controlsWhite());
            }
        }

        for (int rowIndex = 0; rowIndex < boardState.length; rowIndex++) {
            for (int colIndex = 0; colIndex < boardState[0].length; colIndex++) {
                piece currentPiece = boardState[rowIndex][colIndex];
                SquareButton currentTile = squares[rowIndex][colIndex];

                boolean squareIsHidden = hideEverything || (visibleSquares != null && visibleSquares[rowIndex][colIndex] == false);
                currentTile.setHidden(squareIsHidden);

                // Turning the checked king's square red (fog still covers it if the square is hidden).
                boolean squareIsCheckedKing = checkedKingPosition != null
                        && checkedKingPosition[0] == rowIndex + 1 && checkedKingPosition[1] == colIndex + 1;
                currentTile.setInCheck(squareIsCheckedKing);

                // Hidden squares never show a piece, even if one is there.
                if (currentPiece == null || squareIsHidden) {
                    currentTile.setIcon(null);
                    currentTile.setEffectMarker(null);
                    continue;
                }

                // When the opponent's effects are hidden, only this player's own effects are marked.
                // Once the game is over every effect is shown, like the fog being lifted.
                boolean effectIsHidden = currentGame.isOpponentEffectsHidden()
                        && currentGame.isOver() == false
                        && currentPiece.pieceIsWhite() != owner.controlsWhite();

                if (effectIsHidden) {
                    currentTile.setEffectMarker(null);
                }
                else {
                    currentTile.setEffectMarker(getEffectText(currentPiece));
                }

                // If the window is not on screen yet the tile has no size, so fall back on the default size.
                int cellSize = Math.min(currentTile.getWidth(), currentTile.getHeight());
                if (cellSize <= 0) {
                    cellSize = currentTile.getPreferredSize().width;
                }

                currentTile.setIcon(currentPiece.getPieceIcon(cellSize));
            }
        }

        statusPanel.setTurn(currentGame.getTurnName());
        updatePrompt();

        // Showing the next effect this player has to place under the mouse, or nothing once they are done.
        // Nothing is shown while the board is covered.
        pieceEffect effectToPlace = currentGame.getNextEffectToPlace(owner);

        if (effectToPlace == null || hideEverything) {
            cursorLabel.setText(null);
        }
        else {
            cursorLabel.setText(effectToPlace.getName());
        }
    }

    // Returns the hover text listing the piece's effects, or null if it has none.
    private String getEffectText(piece pieceDescribing) {
        if (pieceDescribing.hasEffects() == false) {
            return null;
        }

        String text = "<html>";

        for (pieceEffect effect : pieceDescribing.getEffects()) {
            text += "<b>" + effect.getName() + "</b>: " + effect.getDescription() + "<br>";
        }

        return text + "</html>";
    }

    // Updates the status bar, and when the boards take turns being covered also the banner and the card over the board.
    private void updatePrompt() {
        // While effects are being placed, the status bar says what to place instead of the game's message.
        boolean placingEffects = currentGame.isPlacingEffects();
        String message = currentGame.getStatusMessage();

        if (placingEffects) {
            message = getPlacingMessage();
        }

        if (handoff == null) {
            statusPanel.showMessage(message);
            return;
        }

        String ownerName = currentGame.getColorName(owner);
        String opponentName = currentGame.getColorName(currentGame.getOpponent(owner));

        // Game over: the fog is lifted, so just show the result.
        if (currentGame.isOver()) {
            statusPanel.showMessage(currentGame.getStatusMessage());
            promptBanner.showCalm("Game over", currentGame.getStatusMessage());
            coverCard.hideCard();
        }

        // This player has moved (or placed their effects) and is looking at their updated board.
        else if (handoff.isWaitingToEnd(owner)) {
            String bannerTitle = "Review your move";
            if (placingEffects) {
                bannerTitle = "Effects placed";
            }

            statusPanel.showMessage(message);
            promptBanner.showAction(bannerTitle, "Click End Turn when you are ready to pass to " + opponentName,
                    "End Turn", () -> handoff.endTurn(owner));
            coverCard.hideCard();
        }

        // Both boards are covered and it is this player's turn.
        else if (handoff.isWaitingToStart(owner)) {
            statusPanel.showMessage(message);
            promptBanner.showAction("Your turn is ready", "Click Start Turn on the board below");
            coverCard.showCard(ownerName + "'s turn", "Make sure " + opponentName + " isn't looking",
                    "Start Turn", () -> handoff.startTurn(owner));
        }

        // This player is taking their turn.
        else if (handoff.isRevealedTo(owner)) {
            String bannerDetail = "Make your move";
            if (placingEffects) {
                bannerDetail = "Click your pieces to give them effects";
            }

            statusPanel.showMessage(message);
            promptBanner.showCalm("Your turn", bannerDetail);
            coverCard.hideCard();
        }

        // The opponent is taking their turn (or has moved and not clicked End Turn yet).
        else {
            statusPanel.showMessage("Board hidden");
            promptBanner.showCalm("Board hidden", "Waiting for " + opponentName + " to finish their turn");
            coverCard.showCard("Board hidden", opponentName + " is taking their turn");
        }
    }

    // Handles a click on a square.
    //     Click one of your pieces to select it.
    //     Click a tile it can move to in order to move it.
    //     Click it again (or an empty tile) to clear the selection.
    private void handleSquareClick(SquareButton square) {

        if (currentGame.isOver()) {
            statusPanel.showMessage(currentGame.getStatusMessage());
            return;
        }

        // When the boards take turns being covered, blocking clicks while this board is covered or waiting for End Turn.
        // The prompt in the status bar already says what to do, so it is shown again.
        if (handoff != null && (handoff.isRevealedTo(owner) == false || handoff.isWaitingToEnd(owner))) {
            updatePrompt();
            return;
        }

        // While effects are being placed, a click gives this player's next effect to the clicked piece instead of moving.
        if (currentGame.isPlacingEffects()) {
            handleEffectPlacingClick(square);
            return;
        }

        // Blocking clicks when it is not this window's player's turn.
        if (currentGame.isPlayersTurn(owner) == false) {
            statusPanel.showMessage("Wait for " + currentGame.getTurnName() + " to move");
            return;
        }

        // Clicking the already selected square clears the selection.
        if (selected == square) {
            clearSelection();
            statusPanel.showMessage("Selection cleared");
            return;
        }

        // If a piece is selected and the clicked square is one it can move to, make the move.
        // The game moves the piece and then tells every window to redraw.
        if (selected != null && isMoveableTile(square.getPosition())) {
            piece pieceMoving = currentGame.getBoard().getPiece(selected.getPosition());
            
            int[] oldPosition = selected.getPosition();
            int oldCol = oldPosition[1];
            
            int[] newPosition = square.getPosition();
            int newCol = newPosition[1]; 

            // A king that has not moved yet and moves two squares along its row is castling.
            // Checking the row and the exact distance so kings with effects (e.g. Knight Blood, Mimic) do not castle by accident.
            // Every other king move is a normal move and is made below.
            boolean isCastling = pieceMoving instanceof king
                    && pieceMoving.hasMoved() == false
                    && newPosition[0] == oldPosition[0]
                    && Math.abs(newCol - oldCol) == 2;

            if (isCastling) {
                clearSelection();
                currentGame.performCastle(pieceMoving, newPosition);
                return;
            }

            clearSelection();

            // A pawn reaching the last row is promoted, so ask which piece it should become.
            // Closing the window instead of picking cancels the move.
            if (currentGame.getBoard().isPromotionMove(pieceMoving, newPosition)) {
                String promotionChoice = PromotionDialog.ask(this, pieceMoving.pieceIsWhite());

                if (promotionChoice == null) {
                    statusPanel.showMessage("Promotion cancelled");
                    return;
                }

                currentGame.makeMove(pieceMoving, newPosition, promotionChoice);
                return;
            }

            currentGame.makeMove(pieceMoving, newPosition);
            return;
        }

        piece clickedPiece = currentGame.getBoard().getPiece(square.getPosition());

        // If the player clicked one of their own pieces, select it.
        if (clickedPiece != null && clickedPiece.pieceIsWhite() == owner.controlsWhite()) {
            clearSelection();

            selected = square;
            square.setSelected(true);
            ArrayList<int[]> moveableTilesCandidates;
            moveableTilesCandidates = clickedPiece.getVisibleTiles(currentGame.getBoard());

            for (int[] destinationPosition : moveableTilesCandidates) {
                board boardClone = currentGame.getBoard().copyBoard();
                piece clonePieceMoving = boardClone.getPiece(selected.getPosition());

                player clonedMovingPlayer = currentGame.getCurrentPlayer().copyPlayer();
                player clonedWaitingPlayer = currentGame.getCurrentPlayer().getOpponent().copyPlayer();

                clonedMovingPlayer.connectOpponent(clonedWaitingPlayer);
                clonedWaitingPlayer.connectOpponent(clonedMovingPlayer);

                clonedMovingPlayer.getPieces(boardClone.getBoardState());
                clonedWaitingPlayer.getPieces(boardClone.getBoardState());

                boardClone.movePiece(clonedWaitingPlayer, clonePieceMoving, destinationPosition);
                if (boardClone.playerIsInCheck(clonedWaitingPlayer, clonedMovingPlayer) == false) {
                    moveableTiles.add(destinationPosition);

                    // Highlighting the tile green so the player can see where the piece can go.
                    squares[destinationPosition[0] - 1][destinationPosition[1] - 1].setMoveTarget(true);
                }
            }

            statusPanel.showMessage("Selected " + square.getSquareName());
            return;
        }

        // Otherwise the player clicked an empty tile or an opponent's piece they cannot move to.
        clearSelection();
    }

    // Handles a click while effects are being placed.
    // Gives this player's next effect to the clicked piece if it is one of their pieces and the effect can go on it.
    // The game tells every window to redraw after an effect is placed.
    private void handleEffectPlacingClick(SquareButton square) {
        pieceEffect effectToPlace = currentGame.getNextEffectToPlace(owner);

        // This player is done, but the other player is still placing theirs.
        if (effectToPlace == null) {
            statusPanel.showMessage(getPlacingMessage());
            return;
        }

        String effectName = effectToPlace.getName();
        piece clickedPiece = currentGame.getBoard().getPiece(square.getPosition());

        if (clickedPiece == null || clickedPiece.pieceIsWhite() != owner.controlsWhite()) {
            statusPanel.showMessage("Click one of your own pieces to give it " + effectName);
            return;
        }

        if (clickedPiece.hasEffects()) {
            statusPanel.showMessage("That " + clickedPiece + " already has an effect. A piece can only have one");
            return;
        }

        if (currentGame.placeEffect(owner, clickedPiece) == false) {
            statusPanel.showMessage(effectName + " cannot go on a " + clickedPiece);
        }
    }

    // Returns the status bar message shown while effects are being placed.
    private String getPlacingMessage() {
        pieceEffect effectToPlace = currentGame.getNextEffectToPlace(owner);

        if (effectToPlace == null) {
            return "Waiting for " + currentGame.getColorName(currentGame.getOpponent(owner)) + " to finish placing effects";
        }

        int effectsLeft = currentGame.getEffectsLeftToPlace(owner);
        return "Click one of your pieces to give it " + effectToPlace.getName() + " (" + effectsLeft + " left to place)";
    }

    // Moves the effect label to follow the mouse. point is the mouse's position on the passed square.
    // The label is put over the whole window (as its glass pane) the first time this runs, since the window does not exist yet
    // when this board is made.
    private void moveCursorLabel(SquareButton square, Point point) {
        JRootPane rootPane = getRootPane();

        if (rootPane == null) {
            return;
        }

        // Sizing the label to cover the whole window right away, since the window would not size it until it is next resized.
        if (rootPane.getGlassPane() != cursorLabel) {
            rootPane.setGlassPane(cursorLabel);
            cursorLabel.setBounds(0, 0, rootPane.getWidth(), rootPane.getHeight());
            cursorLabel.setVisible(true);
            rootPane.revalidate();
        }

        cursorLabel.setMousePoint(SwingUtilities.convertPoint(square, point, cursorLabel));
    }

    // Returns true if the selected piece can move to the passed position.
    // Comparing by element since contains() compares the arrays' addresses.
    private boolean isMoveableTile(int[] position) {
        for (int[] tile : moveableTiles) {
            if (tile[0] == position[0] && tile[1] == position[1]) {
                return true;
            }
        }

        return false;
    }

    // Unhighlights the selected square and its move tiles, and forgets its moves.
    private void clearSelection() {
        if (selected != null) {
            selected.setSelected(false);
            selected = null;
        }

        for (int[] tile : moveableTiles) {
            squares[tile[0] - 1][tile[1] - 1].setMoveTarget(false);
        }

        moveableTiles.clear();
    }

    public void connectBoard(board gameBoard) {
        connectedBoard = gameBoard;
    }

    public piece[][] getConnectedGameState() {
        return connectedBoard.getBoardState();
    }

}
