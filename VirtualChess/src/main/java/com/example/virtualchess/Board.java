package com.example.virtualchess;

import java.util.ArrayList;
import java.util.List;

public class Board {
    private Piece[][] board;
    private int movesSinceCaptureOrPawn;
    private boolean canClaimDraw;
    private List<String> boardHistory;
    private Pawn enPassantTarget;

    public Board() {
        board = new Piece[8][8];
        initializeBoard();
        movesSinceCaptureOrPawn = 0;
        canClaimDraw = false;
        boardHistory = new ArrayList<>();
        saveBoardState();
    }

    private void initializeBoard() {
        // Initialize black pieces
        setupPieces(0, "black");
        setupPawns(1, "black");

        // Initialize white pieces
        setupPieces(7, "white");
        setupPawns(6, "white");

        // Empty boxes are already initialized to null by default
    }

    private void setupPieces(int row, String color) {
        String[] pieceOrder = {"Rook", "Knight", "Bishop", "Queen", "King", "Bishop", "Knight", "Rook"};
        for (int i = 0; i < 8; i++) {
            switch (pieceOrder[i]) {
                case "Rook":
                    board[row][i] = new Rook(color);
                    break;
                case "Knight":
                    board[row][i] = new Knight(color);
                    break;
                case "Bishop":
                    board[row][i] = new Bishop(color);
                    break;
                case "Queen":
                    board[row][i] = new Queen(color);
                    break;
                case "King":
                    board[row][i] = new King(color);
                    break;
            }
        }
    }

    private void setupPawns(int row, String color) {
        for (int i = 0; i < 8; i++) {
            board[row][i] = new Pawn(color);
        }
    }

    public void showBoard() {
        System.out.println("  a b c d e f g h");
        for (int i = 0; i < board.length; i++) {
            System.out.print((8 - i) + " ");
            for (int j = 0; j < board[i].length; j++) {
                System.out.print((board[i][j] == null ? "- " : board[i][j].getName() + " "));
            }
            System.out.println();
        }
    }

    public Piece getPiece(int x, int y) {
        return isValidCoordinate(x, y) ? board[x][y] : null;
    }

    public void setPiece(int x, int y, Piece piece) {
        if (isValidCoordinate(x, y)) {
            board[x][y] = piece;
        }
    }

    private boolean isValidCoordinate(int x, int y) {
        return x >= 0 && x < 8 && y >= 0 && y < 8;
    }

    public MoveResult movePiece(int originX, int originY, int destinationX, int destinationY, String turn, Character promotionChoice) {
        Piece piece = getPiece(originX, originY);
        if (piece == null) {
            return new MoveResult(false, false, false, "There is no piece at the selected position.");
        }
        if (!piece.getColor().equals(turn)) {
            return new MoveResult(false, false, false, "It's not your turn or you're trying to move an opponent's piece.");
        }
        if (piece.isValidMove(originX, originY, destinationX, destinationY, this)) {
            Piece destinationPiece = getPiece(destinationX, destinationY);
            if (destinationPiece != null && destinationPiece.getColor().equals(turn)) {
                return new MoveResult(false, false, false, "You cannot capture your own piece.");
            }

            // Save state before movement
            Piece tempPiece = destinationPiece;
            boolean originalHasMoved = piece.hasMoved();

            // Perform the movement
            piece.setPosition(destinationX, destinationY);
            board[destinationX][destinationY] = piece;
            board[originX][originY] = null;

            // Check if the king is in check
            if (isInCheck(turn)) {

                board[originX][originY] = piece;
                board[destinationX][destinationY] = tempPiece;
                piece.setPosition(originX, originY);
                return new MoveResult(false, false, false, "Invalid move. You cannot leave your king in check.");
            }

            // Check for pawn promotion
            MoveResult specialMoveResult = handleSpecialMoves(piece, originX, originY, destinationX, destinationY, tempPiece, promotionChoice);
            if (!specialMoveResult.isMoveSuccessful()) {
                // If promotion is needed, return the result
                return specialMoveResult;
            }

            // Update game status
            updateGameState(piece, destinationPiece);

            saveBoardState();
            return specialMoveResult;
        } else {
            return new MoveResult(false, false, false, "Invalid move.");
        }
    }

    private MoveResult handleSpecialMoves(Piece piece, int originX, int originY, int destinationX, int destinationY, Piece tempPiece, Character promotionChoice) {
        // Castling
        if (piece instanceof King && Math.abs(destinationY - originY) == 2) {
            ((King) piece).performCastling(originX, originY, destinationX, destinationY, this);
        }

        boolean enPassantPerformed = handleEnPassant(piece, originX, originY, destinationX, destinationY, tempPiece);
        if (enPassantPerformed) {
            return new MoveResult(true, false, true, null); // En passant was done, no more needs to be done.
        }

        // pawn promotion
        if (piece instanceof Pawn && ((Pawn) piece).isInPromotionRow()) {
            if (promotionChoice == null) {
                // Promotion needed but no choice provided
                // Reverse movement
                board[originX][originY] = piece;
                board[destinationX][destinationY] = tempPiece;
                piece.setPosition(originX, originY);
                return new MoveResult(false, true, false, null);
            }
            Piece promotedPiece = ((Pawn) piece).promote(promotionChoice);
            board[destinationX][destinationY] = promotedPiece;
            promotedPiece.setPosition(destinationX, destinationY);
            piece = promotedPiece;
        }

        return new MoveResult(true, false, false, null);
    }

    private boolean handleEnPassant(Piece piece, int originX, int originY, int destinationX, int destinationY, Piece tempPiece) {
        if (piece instanceof Pawn) {
            Pawn pawn = (Pawn) piece;

            // Check if it's an en passant move
            if (Math.abs(destinationY - originY) == 1 && destinationX - originX == (pawn.getColor().equals("white") ? -1 : 1)) {
                int capturedPawnX = originX;
                int capturedPawnY = destinationY;
                Piece adjacentPiece = getPiece(capturedPawnX, capturedPawnY);

                if (adjacentPiece instanceof Pawn && ((Pawn) adjacentPiece).isEnPassantTarget() &&
                        !adjacentPiece.getColor().equals(pawn.getColor())) {
                    // En passant capture: removes the captured pawn
                    board[capturedPawnX][capturedPawnY] = null;
                    System.out.println("En passant move completed");

                    // Reset the en passant target square after the capture
                    ((Pawn) adjacentPiece).setEnPassantTarget(false);
                    enPassantTarget = null;
                    return true;
                }
            }

            // Reset the previous en passant target square after verification
            if (enPassantTarget != null) {
                enPassantTarget.setEnPassantTarget(false);
                enPassantTarget = null;
            }

            // Set a new en passant target square if the pawn advances two squares.
            if (Math.abs(destinationX - originX) == 2) {
                pawn.setEnPassantTarget(true);
                enPassantTarget = pawn;
            }
        }
        return false;
    }

    private void updateGameState(Piece piece, Piece destinationPiece) {
        // Update hasMoved
        piece.setHasMoved(true);

        // Update movement counter
        if (destinationPiece != null || piece instanceof Pawn) {
            movesSinceCaptureOrPawn = 0;
        } else {
            movesSinceCaptureOrPawn++;
        }

        // Check if you can claim tables
        if (movesSinceCaptureOrPawn >= 100) { // 50 full movements = 100 half movements
            canClaimDraw = true;
        }
    }

    public boolean drownedKing(String color) {
        if (isInCheck(color)) {
            return false; // It is not a stalemate if the king is not in check.
        }
        return !hasLegalMoves(color);
    }

    public boolean isCheckmate(String color) {
        if (!isInCheck(color)) {
            return false; // It's not checkmate if it's not in check.
        }
        return !hasLegalMoves(color);
    }

    private boolean hasLegalMoves(String color) {
        List<int[]> playerPieces = getAllPiecesPositions(color);

        for (int[] position : playerPieces) {
            int originX = position[0];
            int originY = position[1];
            Piece piece = board[originX][originY];

            for (int destinationX = 0; destinationX < 8; destinationX++) {
                for (int destinationY = 0; destinationY < 8; destinationY++) {
                    if (piece.isValidMove(originX, originY, destinationX, destinationY, this)) {
                        // Simulate movement
                        Piece tempPiece = board[destinationX][destinationY];
                        board[destinationX][destinationY] = piece;
                        board[originX][originY] = null;
                        piece.setPosition(destinationX, destinationY);

                        boolean kingInCheck = isInCheck(color);

                        // Reverse motion
                        board[originX][originY] = piece;
                        board[destinationX][destinationY] = tempPiece;
                        piece.setPosition(originX, originY);

                        if (!kingInCheck) {
                            return true; // There is at least one legal movement
                        }
                    }
                }
            }
        }
        return false; // No legal moves
    }

    public boolean isObstructed(int originX, int originY, int destinationX, int destinationY) {
        int deltaX = Integer.signum(destinationX - originX);
        int deltaY = Integer.signum(destinationY - originY);
        int x = originX + deltaX;
        int y = originY + deltaY;

        while (x != destinationX || y != destinationY) {
            if (board[x][y] != null) {
                return true; // There's a piece in the way
            }
            x += deltaX;
            y += deltaY;
        }
        return false;
    }

    public int[] findKing(String color) {
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Piece piece = board[x][y];
                if (piece instanceof King && piece.getColor().equals(color)) {
                    return new int[]{x, y};
                }
            }
        }
        return null; // The king was not found
    }

    public boolean isInCheck(String color) {
        int[] kingPosition = findKing(color);
        if (kingPosition == null) {
            return false; // The king was not found
        }
        int kingX = kingPosition[0];
        int kingY = kingPosition[1];

        String opponentColor = color.equals("white") ? "black" : "white";

        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Piece piece = board[x][y];
                if (piece != null && piece.getColor().equals(opponentColor)) {
                    if (piece.isValidMove(x, y, kingX, kingY, this)) {
                        return true; // The king is in check
                    }
                }
            }
        }
        return false; // The king is not in check
    }

    public boolean canClaimDraw() {
        return canClaimDraw;
    }

    public boolean isInsufficientMaterial() {
        int whitePieces = 0, blackPieces = 0;
        int whiteKnights = 0, blackKnights = 0;
        int whiteBishops = 0, blackBishops = 0;

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece piece = board[i][j];
                if (piece != null && !(piece instanceof King)) {
                    if (piece.getColor().equals("white")) {
                        whitePieces++;
                        if (piece instanceof Knight) whiteKnights++;
                        if (piece instanceof Bishop) whiteBishops++;
                    } else {
                        blackPieces++;
                        if (piece instanceof Knight) blackKnights++;
                        if (piece instanceof Bishop) blackBishops++;
                    }
                }
            }
        }

        if (whitePieces == 0 && blackPieces == 0) {
            return true;
        }
        if ((whitePieces == 1 && blackPieces == 0 && whiteKnights == 1) ||
                (blackPieces == 1 && whitePieces == 0 && blackKnights == 1)) {
            return true;
        }
        if ((whitePieces == 1 && blackPieces == 0 && whiteBishops == 1) ||
                (blackPieces == 1 && whitePieces == 0 && blackBishops == 1)) {
            return true;
        }
        if (whitePieces == 1 && blackPieces == 1 &&
                whiteBishops == 1 && blackBishops == 1 &&
                areBishopsInSameSquareColor()) {
            return true;
        }

        return false;
    }

    private boolean areBishopsInSameSquareColor() {
        Boolean whiteBishopOnWhiteSquare = null, blackBishopOnWhiteSquare = null;

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece piece = board[i][j];
                if (piece instanceof Bishop) {
                    boolean isOnWhiteSquare = (i + j) % 2 == 0;
                    if (piece.getColor().equals("white")) {
                        whiteBishopOnWhiteSquare = isOnWhiteSquare;
                    } else {
                        blackBishopOnWhiteSquare = isOnWhiteSquare;
                    }
                }
            }
        }
        return whiteBishopOnWhiteSquare != null && blackBishopOnWhiteSquare != null &&
                whiteBishopOnWhiteSquare.equals(blackBishopOnWhiteSquare);
    }

    public boolean checkRepetition() {
        int count = 0;
        String currentState = boardHistory.get(boardHistory.size() - 1);

        for (String state : boardHistory) {
            if (state.equals(currentState)) {
                count++;
            }
        }

        return count > 3;
    }

    private void saveBoardState() {
        StringBuilder state = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                state.append(board[i][j] == null ? "-" : board[i][j].getName());
            }
        }
        boardHistory.add(state.toString());
    }

    public List<int[]> getAllPiecesPositions(String color) {
        List<int[]> positions = new ArrayList<>();
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Piece piece = board[x][y];
                if (piece != null && piece.getColor().equals(color)) {
                    positions.add(new int[]{x, y});
                }
            }
        }
        return positions;
    }

    public List<int[]> getValidMoves(int originX, int originY, String turn) {
        List<int[]> validMoves = new ArrayList<>();
        Piece piece = getPiece(originX, originY);

        if (piece == null || !piece.getColor().equals(turn)) {
            return validMoves; // There is no piece, or it does not belong to the current player
        }

        // Verify each possible move
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                if (piece.isValidMove(originX, originY, x, y, this)) {
                    // Simulate the move
                    Piece tempDestination = getPiece(x, y);

                    // Save the original position
                    piece.setPosition(x, y);
                    setPiece(x, y, piece);
                    setPiece(originX, originY, null);

                    // Check if the move does not leave the king in check or put the king in check
                    boolean moveIsValid = !isInCheck(turn);

                    // Undo the simulated move
                    piece.setPosition(originX, originY);
                    setPiece(originX, originY, piece);
                    setPiece(x, y, tempDestination);

                    // Only add the move if it is valid
                    if (moveIsValid) {
                        validMoves.add(new int[]{x, y});
                    }
                }
            }
        }

        return validMoves;
    }

    /**
     * Method to check if a cell is being attacked by a piece of a specific color.
     * @param x coordinate of the cell.
     * @param y coordinate of the cell.
     * @param attackerColor Color of the attacking pieces.
     * @return true if the cell is being attacked, false otherwise.
     */
    public boolean isCellUnderAttack(int x, int y, String attackerColor) {
        List<int[]> attackerPieces = getAllPiecesPositions(attackerColor);
        for (int[] pos : attackerPieces) {
            int attackerX = pos[0];
            int attackerY = pos[1];
            Piece attackerPiece = getPiece(attackerX, attackerY);
            if (attackerPiece != null) {
                if (attackerPiece instanceof Pawn) {
                    // Determine the attack direction based on the pawn's color
                    int direction = attackerPiece.getColor().equals("white") ? -1 : 1;

                    // Check diagonal attacks left and right
                    if ((attackerX + direction == x) && (Math.abs(attackerY - y) == 1)) {
                        return true;
                    }
                } else {
                    // For other pieces, use isValidMove as before
                    if (attackerPiece.isValidMove(attackerX, attackerY, x, y, this)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public void setupCastlingScenario() {
        clearBoard(); // Clear the board

        // Place white king and rooks
        board[7][4] = new King("white");   // White king on e1 (row 7, column 4)
        board[7][0] = new Rook("white");   // White rook on a1 (row 7, column 0)
        board[7][7] = new Rook("white");   // White rook on h1 (row 7, column 7)

        // Place black king and rooks
        board[0][4] = new King("black");   // Black king on e8 (row 0, column 4)
        board[0][0] = new Rook("black");   // Black rook on a8 (row 0, column 0)
        board[0][7] = new Rook("black");   // Black rook on h8 (row 0, column 7)

        saveBoardState(); // Save the current board state
    }

    public void setupPawnPromotionScenario() {
        clearBoard(); // Clear the board

        // Place kings
        board[7][4] = new King("white");  // White king on e1 (row 7, column 4)
        board[0][4] = new King("black");  // Black king on e8 (row 0, column 4)

        // Place pawns
        board[1][1] = new Pawn("white"); // White pawn on e2 (row 6, column 4) ready for promotion
        board[6][0] = new Pawn("white"); // White pawn on a2 (row 6, column 0) does not threaten

        saveBoardState(); // Save the current board state
    }

    public void reset() {
        board = new Piece[8][8];
        initializeBoard(); // Set up the pieces in their initial positions
    }

    public void clearBoard() {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                board[i][j] = null;
            }
        }
    }

    public void setupEnPassantScenario() {
        clearBoard(); // Clear the board

        // Place kings
        board[7][4] = new King("white");   // White king on e1 (row 7, column 4)
        board[0][4] = new King("black");   // Black king on e8 (row 0, column 4)

        // Place pawns
        board[6][3] = new Pawn("black"); // Black pawn on d2 (row 6, column 3) - original position
        board[3][4] = new Pawn("white"); // White pawn on e5 (row 3, column 4)

        // Simulate the black pawn's double move from d2 to d4
        board[3][3] = new Pawn("black"); // Black pawn on d4 (row 3, column 3)
        board[6][3] = null; // Remove the black pawn from d2

        // Set the en passant target
        enPassantTarget = (Pawn) board[3][3];
        enPassantTarget.setEnPassantTarget(true);

        saveBoardState(); // Save the current board state
    }
}