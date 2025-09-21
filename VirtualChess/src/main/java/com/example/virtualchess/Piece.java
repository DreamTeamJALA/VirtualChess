package com.example.virtualchess;

public abstract class Piece {
    protected String color; // "white" or "black"
    protected String name;  // Representation of the piece
    protected boolean hasMoved;
    protected int rows;
    protected int columns;

    public Piece(String color) {
        this.color = color;
        this.hasMoved = false;
    }

    public String getColor() {
        return color;
    }

    public String getName() {
        return name;
    }

    public abstract boolean isValidMove(int originX, int originY, int destinationX, int destinationY, Board board);

    @Override
    public String toString() {
        return name;
    }

    public void setHasMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }

    public boolean hasMoved() {
        return hasMoved;
    }

    public void setPosition(int row, int column) {
        this.rows = row;
        this.columns = column;
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }
}
