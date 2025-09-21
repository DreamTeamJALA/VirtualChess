package com.example.virtualchess;

public class Queen extends Piece {
    public Queen(String color) {
        super(color);
        this.name = color.equals("white") ? "Q" : "q";
    }

    @Override
    public boolean isValidMove(int originX, int originY, int destinationX, int destinationY, Board board) {
        int deltaX = Math.abs(destinationX - originX);
        int deltaY = Math.abs(destinationY - originY);

        if (originX == destinationX || originY == destinationY || deltaX == deltaY) {
            if (!board.isObstructed(originX, originY, destinationX, destinationY)) {
                Piece destinationPiece = board.getPiece(destinationX, destinationY);
                if (destinationPiece == null || !destinationPiece.getColor().equals(this.color)) {
                    return true;
                }
            }
        }
        return false;
    }
}