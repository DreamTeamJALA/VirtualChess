package com.example.virtualchess;
public class Pawn extends Piece {
    private boolean hasMoved;
    private boolean isEnPassantTarget;

    public Pawn(String color) {
        super(color);
        this.name = color.equals("white") ? "P" : "p";
        this.hasMoved = false;
        this.isEnPassantTarget = false;
    }

    public void setHasMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }
    public void setEnPassantTarget(boolean isEnPassantTarget) {
        this.isEnPassantTarget = isEnPassantTarget;
    }

    public boolean isEnPassantTarget() {
        return isEnPassantTarget;
    }

    @Override
    public boolean isValidMove(int originX, int originY, int destinationX, int destinationY, Board board) {
        int direction = color.equals("white") ? -1 : 1;
        int startRow = color.equals("white") ? 6 : 1;

        // Move one square forward
        if (destinationX == originX + direction && destinationY == originY && board.getPiece(destinationX, destinationY) == null) {
            return true;
        }

        // Initial move of two squares
        if (!hasMoved && originX == startRow && destinationX == originX + 2 * direction && destinationY == originY &&
                board.getPiece(destinationX, destinationY) == null && board.getPiece(originX + direction, destinationY) == null) {
            return true;
        }

        // Capture diagonally
        if (destinationX == originX + direction && Math.abs(destinationY - originY) == 1) {
            Piece destinationPiece = board.getPiece(destinationX, destinationY);
            if (destinationPiece != null && !destinationPiece.getColor().equals(this.color)) {
                return true;
            }
        }

        // En Passant
        if (Math.abs(destinationY - originY) == 1 && destinationX == originX + direction) {
            Piece adjacentPiece = board.getPiece(originX, destinationY);
            if (adjacentPiece instanceof Pawn && ((Pawn) adjacentPiece).isEnPassantTarget() &&
                    !adjacentPiece.getColor().equals(this.color)) {
                return true;
            }
        }

        // Invalid move
        return false;
    }

    public Piece promote(char promotionChoice) {
        if (!isInPromotionRow()) {
            return this;
        }


        switch (Character.toUpperCase(promotionChoice)) {
            case 'Q':
                return new Queen(this.color);
            case 'R':
                return new Rook(this.color);
            case 'B':
                return new Bishop(this.color);
            case 'N':
                return new Knight(this.color);
            default:
                return this;
        }
    }
    public boolean isInPromotionRow() {
        return (this.color.equals("white") && this.getRows() == 0) || (this.color.equals("black") && this.getRows() == 7);
    }
}
