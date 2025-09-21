package com.example.virtualchess;

public class Knight extends Piece {
    public Knight(String color) {
        super(color);
        this.name = color.equals("white") ? "N" : "n";
    }

    @Override
    public boolean isValidMove(int originX, int originY, int destinationX, int destinationY, Board board) {
        int deltaX = Math.abs(destinationX - originX);
        int deltaY = Math.abs(destinationY - originY);

        if ((deltaX == 2 && deltaY == 1) || (deltaX == 1 && deltaY == 2)) {
            Piece destinationPiece = board.getPiece(destinationX, destinationY);
            if (destinationPiece == null || !destinationPiece.getColor().equals(this.color)) {
                return true;
            }
        }
        return false;
    }
}