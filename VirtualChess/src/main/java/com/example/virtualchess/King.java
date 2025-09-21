package com.example.virtualchess;

public class King extends Piece {
    public King(String color) {
        super(color);
        this.name = color.equals("white") ? "K" : "k";
    }

    @Override
    public boolean isValidMove(int originX, int originY, int destinationX, int destinationY, Board board) {
        int deltaX = Math.abs(destinationX - originX);
        int deltaY = Math.abs(destinationY - originY);

        // Normal king move
        if ((deltaX <= 1) && (deltaY <= 1)) {
            Piece destinationPiece = board.getPiece(destinationX, destinationY);
            if (destinationPiece == null || !destinationPiece.getColor().equals(this.color)) {
                return true;
            }
        }

        // Castling
        if (!hasMoved && deltaX == 0 && Math.abs(deltaY) == 2) {
            return isCastlingValid(originX, originY, destinationY, board);
        }
        return false;
    }

    private boolean isCastlingValid(int kingX, int kingY, int destinationY, Board board) {
        boolean isKingSide = destinationY > kingY;
        int rookY = isKingSide ? 7 : 0;

        Piece rookPiece = board.getPiece(kingX, rookY);
        if (!(rookPiece instanceof Rook) || rookPiece.hasMoved()) {
            return false;
        }

        // Check if path is clear
        int step = isKingSide ? 1 : -1;
        for (int y = kingY + step; y != rookY; y += step) {
            if (board.getPiece(kingX, y) != null) {
                return false;
            }
        }

        // Check if king is not in check and doesn't pass through check
        String opponentColor = this.color.equals("white") ? "black" : "white";
        for (int y = kingY; y != destinationY + step; y += step) {
            if (isSquareUnderAttack(kingX, y, board, opponentColor)) {
                return false;
            }
        }

        return true;
    }

    private boolean isSquareUnderAttack(int x, int y, Board board, String attackerColor) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Piece piece = board.getPiece(i, j);
                if (piece != null && piece.getColor().equals(attackerColor)) {
                    if (piece.isValidMove(i, j, x, y, board)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public void performCastling(int originX, int originY, int destinationX, int destinationY, Board board) {
        boolean isKingSide = destinationY > originY;
        int rookOriginY = isKingSide ? 7 : 0;
        int rookDestinationY = isKingSide ? destinationY - 1 : destinationY + 1;

        // Move the rook
        Piece rook = board.getPiece(originX, rookOriginY);
        board.setPiece(originX, rookDestinationY, rook);
        board.setPiece(originX, rookOriginY, null);

        this.setHasMoved(true);
        rook.setHasMoved(true);
    }
}
