package gameClasses;

import java.util.ArrayList;

import gameClasses.pieces.*;

// Places the starting pieces for both players on a board of any size.
//
// How many pieces each player gets:
//     A standard army is 16 pieces on a 64 square board, so it covers a quarter of the board.
//     Each army covers that same quarter of any board, then is scaled by the amount the user picked
//     (e.g. Extra gives 1.25 times as many pieces). On an 8x8 board, Normal is the standard 16 pieces.
//
// Which pieces they are:
//     Not counting the king, a standard army is 8 pawns, 2 rooks, 2 knights, 2 bishops, and 1 queen out of 15 pieces.
//     Those fractions (decimals) are used for an army of any size, e.g. 2/15 of the pieces are rooks.
//     Rooks, knights, and bishops are rounded to even numbers so both sides of the board match.
//     Pawns fill whatever is left after rounding.
//
// Where they go:
//     The king starts in the middle of the back row, with one queen always right next to it.
//     Rooks, then knights, then bishops, then any extra queens fill the back row(s) from the edges in,
//     so on a standard board the back row is the normal rook, knight, bishop, queen, king order.
//     Pawns fill the front row(s) from the middle out.
//     Black's pieces mirror white's from the other side of the board.
public class boardSetup {

    // The amounts the user can pick from, and how many times a normal army each one gives.
    public enum PieceAmount {
        MINIMAL("Minimal", 0.6),
        LESS("Less", 0.8),
        NORMAL("Normal", 1.0),
        EXTRA("Extra", 1.25),
        MAXIMUM("Maximum", 1.5);

        private final String displayName;
        private final double multiplier;

        PieceAmount(String displayName, double multiplier) {
            this.displayName = displayName;
            this.multiplier = multiplier;
        }

        public String getDisplayName() {return displayName;}
        public double getMultiplier() {return multiplier;}
    }

    // The fraction of a standard army (not counting the king) made up of each type of piece.
    private static final double ROOK_SHARE = 2.0 / 15;
    private static final double KNIGHT_SHARE = 2.0 / 15;
    private static final double BISHOP_SHARE = 2.0 / 15;
    private static final double QUEEN_SHARE = 1.0 / 15;
    // Pawns (8/15) are not listed, they get whatever is left over after rounding the others.

    // Places both players' starting pieces on the board.
    public static void setUpPieces(board gameBoard, player whitePlayer, player blackPlayer, PieceAmount amount) {
        int boardSize = gameBoard.getBoardSize();
        int armySize = getArmySize(boardSize, amount);

        placeArmy(gameBoard, whitePlayer, true, armySize);
        placeArmy(gameBoard, blackPlayer, false, armySize);
    }

    // Returns how many pieces (including the king) each player gets.
    public static int getArmySize(int boardSize, PieceAmount amount) {
        // A standard army covers a quarter of the board.
        double armySize = boardSize * boardSize / 4.0 * amount.getMultiplier();

        // Each army can use at most this many rows, so there are always at least two empty rows between them.
        int maxRows = (boardSize - 2) / 2;

        return (int) Math.min(Math.round(armySize), maxRows * boardSize);
    }

    // Places one player's army.
    private static void placeArmy(board gameBoard, player owner, boolean isWhite, int armySize) {
        int boardSize = gameBoard.getBoardSize();

        // Working out how many of each piece using the decimal shares.
        int otherPieces = armySize - 1; // everything except the king

        int rooks = roundToEven(otherPieces * ROOK_SHARE);
        int knights = roundToEven(otherPieces * KNIGHT_SHARE);
        int bishops = roundToEven(otherPieces * BISHOP_SHARE);
        int queens = (int) Math.round(otherPieces * QUEEN_SHARE);
        int pawns = Math.max(0, otherPieces - rooks - knights - bishops - queens);

        // How many rows this army uses, counting from its own edge of the board.
        int rowsUsed = (int) Math.ceil((double) armySize / boardSize);

        // Remembers which squares are taken. [depth][col - 1], where depth 0 is the back row.
        boolean[][] taken = new boolean[rowsUsed][boardSize];

        // The king goes in the middle of the back row (column 5 on an 8x8 board).
        int kingCol = boardSize / 2 + 1;
        spawn(gameBoard, owner, new king(getRow(0, isWhite, boardSize), kingCol));
        taken[0][kingCol - 1] = true;

        // One queen always goes in its normal spot right next to the king (column 4 on an 8x8 board)
        if (queens > 0) {
            int queenCol = kingCol - 1;
            spawn(gameBoard, owner, new queen(getRow(0, isWhite, boardSize), queenCol));
            taken[0][queenCol - 1] = true;
            queens--;
        }

        // The order the other pieces are placed in, from the edges of the back row inward.
        // Any extra queens come last
        ArrayList<String> backPieces = new ArrayList<String>();
        addCopies(backPieces, "rook", rooks);
        addCopies(backPieces, "knight", knights);
        addCopies(backPieces, "bishop", bishops);
        addCopies(backPieces, "queen", queens);

        // Filling the back row from the edges in, so the rooks end up in the corners.
        int nextPiece = 0;

        for (int col : getEdgeInOrder(boardSize)) {
            if (nextPiece >= backPieces.size()) {
                break;
            }

            if (taken[0][col - 1]) {
                continue;
            }

            spawn(gameBoard, owner, createPiece(backPieces.get(nextPiece), getRow(0, isWhite, boardSize), col));
            taken[0][col - 1] = true;
            nextPiece++;
        }

        // Any pieces that did not fit go in the next rows, from the middle out with the strongest first
        int lastPiece = backPieces.size() - 1;

        for (int depth = 1; depth < rowsUsed && lastPiece >= nextPiece; depth++) {
            for (int col : getMiddleOutOrder(boardSize)) {
                if (lastPiece < nextPiece) {
                    break;
                }

                spawn(gameBoard, owner, createPiece(backPieces.get(lastPiece), getRow(depth, isWhite, boardSize), col));
                taken[depth][col - 1] = true;
                lastPiece--;
            }
        }

        // Filling the pawns from the front row back, and each row from the middle out.
        int pawnsPlaced = 0;

        for (int depth = rowsUsed - 1; depth >= 0 && pawnsPlaced < pawns; depth--) {
            for (int col : getMiddleOutOrder(boardSize)) {
                if (pawnsPlaced >= pawns) {
                    break;
                }

                if (taken[depth][col - 1]) {
                    continue;
                }

                int row = getRow(depth, isWhite, boardSize);
                spawn(gameBoard, owner, new pawn(row, col));
                taken[depth][col - 1] = true;
                pawnsPlaced++;
            }
        }
    }

    // Rounds to the nearest even number, e.g. 2.6 -> 2 and 3.2 -> 4.
    private static int roundToEven(double value) {
        return 2 * (int) Math.round(value / 2);
    }

    // Adds the passed name to the list the passed number of times.
    private static void addCopies(ArrayList<String> list, String pieceName, int copies) {
        for (int i = 0; i < copies; i++) {
            list.add(pieceName);
        }
    }

    // Converts a depth (0 = this player's back row) into a board row.
    // White's back row is row 1, black's back row is the last row.
    private static int getRow(int depth, boolean isWhite, int boardSize) {
        if (isWhite) {
            return 1 + depth;
        }

        return boardSize - depth;
    }

    // Returns the columns from the edges inward, switching sides each time.
    // e.g. for 8 columns: 1, 8, 2, 7, 3, 6, 4, 5
    private static int[] getEdgeInOrder(int boardSize) {
        int[] order = new int[boardSize];

        for (int i = 0; i < boardSize; i++) {
            if (i % 2 == 0) {
                order[i] = 1 + i / 2;
            }
            else {
                order[i] = boardSize - i / 2;
            }
        }

        return order;
    }

    // Returns the columns from the middle outward (the edge-in order backwards).
    // e.g. for 8 columns: 5, 4, 6, 3, 7, 2, 8, 1
    private static int[] getMiddleOutOrder(int boardSize) {
        int[] edgeIn = getEdgeInOrder(boardSize);
        int[] order = new int[boardSize];

        for (int i = 0; i < boardSize; i++) {
            order[i] = edgeIn[boardSize - 1 - i];
        }

        return order;
    }

    // Creates a piece of the named type at the passed position.
    private static piece createPiece(String pieceName, int row, int col) {
        if (pieceName.equals("rook")) {return new rook(row, col);}
        if (pieceName.equals("knight")) {return new knight(row, col);}
        if (pieceName.equals("bishop")) {return new bishop(row, col);}
        return new queen(row, col);
    }

    // Places the piece on the board at its own position and gives it to the owner.
    private static void spawn(board gameBoard, player owner, piece pieceSpawning) {
        gameBoard.spawnPiece(pieceSpawning, owner, pieceSpawning.getPosition());
    }
}
