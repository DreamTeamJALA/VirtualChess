package com.example.virtualchess;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Board board = new Board();
        Scanner scanner = new Scanner(System.in);
        String turn = "white";

        while (true) {
            board.showBoard();
            System.out.println("Turn for " + turn + ".");

            // Verify Stalemate
            if (board.drownedKing(turn)) {
                System.out.println("Stalemate! The game is a draw.");
                break;
            }

            if (board.canClaimDraw()) {
                System.out.println("Fifty moves have been made without captures or pawn moves. You may claim a draw.");
                System.out.print("Do you want to claim a draw? (yes/no): ");
                String drawClaim = scanner.nextLine();
                if (drawClaim.equalsIgnoreCase("yes")) {
                    System.out.println("The game is a draw by the fifty-move rule.");
                    break;
                }
            }

            System.out.print("Enter the position of the piece to move (e.g., e2): ");
            String origin = scanner.nextLine();
            System.out.print("Enter the destination position (e.g., e4): ");
            String destination = scanner.nextLine();

            int originY = origin.charAt(0) - 'a';
            int originX = 8 - Character.getNumericValue(origin.charAt(1));
            int destinationY = destination.charAt(0) - 'a';
            int destinationX = 8 - Character.getNumericValue(destination.charAt(1));

            MoveResult moveResult = board.movePiece(originX, originY, destinationX, destinationY, turn, null);

            if (moveResult.isMoveSuccessful()) {

                if (board.isInsufficientMaterial()) {
                    board.showBoard();
                    System.out.println("Insufficient material. The game is a draw.");
                    break;
                }

                // Change shift
                turn = turn.equals("white") ? "black" : "white";

                // Check if the opposing player is in check or checkmate
                if (board.isInCheck(turn)) {
                    if (board.isCheckmate(turn)) {
                        board.showBoard();
                        System.out.println("Checkmate! " + (turn.equals("white") ? "Black" : "White") + " wins.");
                        break;
                    } else {
                        System.out.println("Check! " + capitalize(turn) + "'s king is under attack.");
                    }
                }

                if (board.checkRepetition()) {
                    System.out.println("Turn for " + turn + ".");
                    System.out.println("Repetition rule activated.");

                    System.out.print("Do you want to declare a draw? (y/n): ");
                    String response = scanner.nextLine();
                    if (response.equalsIgnoreCase("y")) {
                        board.showBoard();
                        System.out.println("The game is a draw.");
                        break;
                    } else {
                        System.out.println("Continuing the game...");
                    }
                }
            } else if (moveResult.isPromotionNeeded()) {
                // Handle promotion
                char promotionChoice;
                do {
                    System.out.print("Promote pawn to (Q)Queen, (R)ook, (B)Bishop, or (N)Knight: ");
                    String input = scanner.nextLine().toUpperCase();
                    promotionChoice = input.length() > 0 ? input.charAt(0) : ' ';
                } while ("QRBN".indexOf(promotionChoice) == -1);

                // Try the move again with the promotion choice
                moveResult = board.movePiece(originX, originY, destinationX, destinationY, turn, promotionChoice);

                if (moveResult.isMoveSuccessful()) {

                    if (board.isInsufficientMaterial()) {
                        System.out.println("Insufficient material. The game is a draw.");
                        break;
                    }

                    // Change shift
                    turn = turn.equals("white") ? "black" : "white";

                    // Check if the opposing player is in check or checkmate
                    if (board.isInCheck(turn)) {
                        if (board.isCheckmate(turn)) {
                            board.showBoard();
                            System.out.println("Checkmate! " + (turn.equals("white") ? "Black" : "White") + " wins.");
                            break;
                        } else {
                            System.out.println("Check! " + capitalize(turn) + "'s king is under attack.");
                        }
                    }

                    if (board.checkRepetition()) {
                        System.out.println("Turn for " + turn + ".");
                        System.out.println("Repetition rule activated.");

                        System.out.print("Do you want to declare a draw? (y/n): ");
                        String response = scanner.nextLine();
                        if (response.equalsIgnoreCase("y")) {
                            System.out.println("The game is a draw.");
                            break;
                        } else {
                            System.out.println("Continuing the game...");
                        }
                    }
                } else {
                    // Move failed, show error message
                    System.out.println(moveResult.getErrorMessage());
                }
            } else {
                // Move failed, show error message
                System.out.println(moveResult.getErrorMessage());
            }
        }
        scanner.close();
    }

    private static String capitalize(String text) {
        if (text == null || text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }

    //hola webinar :)
}