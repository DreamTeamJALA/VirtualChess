package com.example.virtualchess;


public class MoveResult {
    private boolean moveSuccessful;
    private boolean promotionNeeded;
    private  boolean enPassantPerformed;
    private String errorMessage;
    public MoveResult(boolean moveSuccessful, boolean promotionNeeded, boolean enPassantPerformed, String errorMessage) {
        this.moveSuccessful = moveSuccessful;
        this.promotionNeeded = promotionNeeded;
        this.enPassantPerformed = enPassantPerformed;
        this.errorMessage = errorMessage;
    }
    public boolean isMoveSuccessful() {
        return moveSuccessful;
    }
    public boolean isPromotionNeeded() {
        return promotionNeeded;
    }
    public boolean isEnPassantPerformed() {
        return enPassantPerformed;
    }
    public String getErrorMessage() {
        return errorMessage;
    }
}