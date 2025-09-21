package com.example.virtualchess;

public class Rook extends Piece {
    public Rook(String color) {
        super(color);
        this.name = color.equals("white") ? "R" : "r";
    }

    @Override
    public boolean isValidMove(int originX, int originY, int destinationX, int destinationY, Board board) {
        if (originX == destinationX || originY == destinationY) {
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