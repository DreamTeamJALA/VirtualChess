package com.example.virtualchess;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.input.MouseEvent;
import javafx.scene.Cursor;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.event.Event;
import javafx.util.Duration;
import javafx.scene.control.Alert.AlertType;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;

import java.util.ArrayList;
import java.util.List;

public class HelloController {
    @FXML
    private GridPane gridPane;

    @FXML
    private ListView<String> moveHistoryListView;

    @FXML
    private TextArea gameMessagesTextArea;

    @FXML
    private ListView<String> whiteCapturesListView;

    @FXML
    private ListView<String> blackCapturesListView;

    @FXML
    private Label whiteTimerLabel;
    @FXML
    private Label blackTimerLabel;



    private ObservableList<String> moveHistory = FXCollections.observableArrayList();
    private Board board;
    private String currentTurn = "white";
    private int[] selectedOrigin = null;
    // Additional instance variables
    private StackPane previousSelectedPane = null; // Reference to the previously selected Pane
    private List<StackPane> highlightedMovePanes = new ArrayList<>(); // Highlighted cells for valid moves

    // Timer variables
    private Integer selectedMinutes = null;
    private boolean unlimitedTime = false;

    private Timeline whiteTimer;
    private Timeline blackTimer;
    private int whiteTimeInSeconds;
    private int blackTimeInSeconds;

    @FXML
    public void initialize() {
        board = new Board();
        createChessBoard();
        placeChessPieces();
        setupCellClickHandlers();

        moveHistoryListView.setItems(moveHistory);
        // Add style class to timer labels for better appearance
        whiteTimerLabel.getStyleClass().add("timer-label");
        blackTimerLabel.getStyleClass().add("timer-label");

        showTimeSelectionDialog();
        startTimers();
    }

    @FXML
    private void openUserGuide() {
        // Create a task to open the PDF file in a separate thread
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                try {
                    // Upload PDF resource
                    var pdfUrl = getClass().getResource("/com/example/virtualchess/userguide/VirtualChess User guide.pdf");

                    if (pdfUrl != null) {
                        // Convert URL to File
                        File pdfFile = new File(pdfUrl.toURI());
                        Desktop.getDesktop().open(pdfFile); // Open the file with the default viewer
                    } else {
                        // If the file is not found, throw an exception
                        throw new IOException("PDF file not found.");
                    }
                } catch (Exception e) {
                    // Report bugs
                    showError("Could not open user guide", "An error occurred while opening the PDF file.");
                    e.printStackTrace();
                }
                return null;
            }
        };

        // Run the task in a separate thread
        new Thread(task).start();
    }

    // Method to display error messages in the graphical interface
    private void showError(String title, String content) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }

    /**
     * Displays a dialog to select the time (in minutes) per player or no limit.
     * Updated the message to be more explicit as requested.
     */
    private void showTimeSelectionDialog() {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Welcome to VirtualChess by Developernautas");
        alert.setHeaderText("To start playing, please indicate the number of minutes the timer will have for each player to make all their moves. \n" +
                "(Unlimited time if you close this window or go to the end of the minute options)");

        ComboBox<String> timeOptions = new ComboBox<>();
        for (int i = 1; i <= 60; i++) {
            i = i + 4;
            timeOptions.getItems().add(i + " minutes");
        }
        timeOptions.getItems().add("No limit");
        timeOptions.setValue("10 minutes"); // default

        alert.getDialogPane().setContent(timeOptions);

        ButtonType okButton = new ButtonType("OK", ButtonType.OK.getButtonData());
        ButtonType cancelButton = new ButtonType("Cancel", ButtonType.CANCEL.getButtonData());
        alert.getButtonTypes().setAll(okButton, cancelButton);

        alert.showAndWait().ifPresent(response -> {
            if (response == okButton) {
                String selection = timeOptions.getValue();
                if ("No limit".equals(selection)) {
                    unlimitedTime = true;
                    selectedMinutes = null;
                } else {
                    unlimitedTime = false;
                    selectedMinutes = Integer.valueOf(selection.split(" ")[0]);
                }
            } else {
                // If canceled, default to no limit
                unlimitedTime = true;
                selectedMinutes = null;
            }
        });
    }

    /**
     * Initializes and starts the timers depending on chosen time.
     * Uses Platform.runLater() in showTimeOutAlert to avoid IllegalStateException.
     */
    private void startTimers() {
        if (unlimitedTime) {
            whiteTimerLabel.setText("White: ∞");
            blackTimerLabel.setText("Black: ∞");
            highlightCurrentPlayer();
            return;
        }

        whiteTimeInSeconds = selectedMinutes * 60;
        blackTimeInSeconds = selectedMinutes * 60;

        whiteTimer = new Timeline(new KeyFrame(
                Duration.seconds(1),
                e -> {
                    whiteTimeInSeconds--;
                    updateTimerLabel(whiteTimerLabel, whiteTimeInSeconds, "White");
                    if (whiteTimeInSeconds <= 0) {
                        whiteTimer.stop();
                        if (blackTimer != null) blackTimer.stop();
                        Platform.runLater(() -> showTimeOutAlert("White"));
                    }
                }
        ));
        whiteTimer.setCycleCount(Timeline.INDEFINITE);

        blackTimer = new Timeline(new KeyFrame(
                Duration.seconds(1),
                e -> {
                    blackTimeInSeconds--;
                    updateTimerLabel(blackTimerLabel, blackTimeInSeconds, "Black");
                    if (blackTimeInSeconds <= 0) {
                        blackTimer.stop();
                        if (whiteTimer != null) whiteTimer.stop();
                        Platform.runLater(() -> showTimeOutAlert("Black"));
                    }
                }
        ));
        blackTimer.setCycleCount(Timeline.INDEFINITE);

        updateTimerLabel(whiteTimerLabel, whiteTimeInSeconds, "White");
        updateTimerLabel(blackTimerLabel, blackTimeInSeconds, "Black");

        // Start with white's timer
        whiteTimer.play();
    }

    private void highlightCurrentPlayer() {
        // Reinicia los estilos de ambos temporizadores
        whiteTimerLabel.setStyle("");
        blackTimerLabel.setStyle("");

        // Resalta el temporizador del jugador actual
        if (currentTurn.equals("white")) {
            whiteTimerLabel.setStyle("-fx-background-color: rgba(0, 255, 0, 0.2); -fx-background-radius: 5;");
        } else if (currentTurn.equals("black")) {
            blackTimerLabel.setStyle("-fx-background-color: rgba(0, 255, 0, 0.2); -fx-background-radius: 5;");
        }
    }

    private void updateTimerLabel(Label label, int totalSeconds, String player) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        label.setText(player + ": " + String.format("%02d:%02d", minutes, seconds));
        // Reset both timer backgrounds
        whiteTimerLabel.setStyle("");
        blackTimerLabel.setStyle("");

        // Highlight the current player's timer when it's their turn
        if (!unlimitedTime && currentTurn.equals(player.toLowerCase())) {
            label.setStyle("-fx-background-color: rgba(0, 255, 0, 0.2); -fx-background-radius: 5;");
        }
    }

    /**
     * Show time out alert using Platform.runLater to avoid IllegalStateException.
     */
    private void showTimeOutAlert(String player) {
        // Player who ran out of time loses
        // Determine the winner: if White ran out of time, Black wins, and vice versa.
        String winner = player.equals("White") ? "Black" : "White";

        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Time Out");
        alert.setHeaderText("Time Out!");
        alert.setContentText(player + " has run out of time.\n" + winner + " wins by time!");
        alert.showAndWait();

        // Game over scenario
        showGameOverDialog(winner + " wins by time out!");
    }

    @FXML
    private void handleEnPassant() {
        resetAllHighlights();
        selectedOrigin = null;
        board.setupEnPassantScenario();
        updateBoardDisplay();
        moveHistory.clear();
        whiteCapturesListView.getItems().clear();
        blackCapturesListView.getItems().clear();
        gameMessagesTextArea.clear();
        currentTurn = "white"; // After the black double move, it's now white's turn
        showAlert("En Passant", "En Passant scenario set up.\n" +
                "To capture en passant, select the white pawn on e5 and move it to d6.");

        unlimitedTime = true;
        if (whiteTimer != null) whiteTimer.stop();
        if (blackTimer != null) blackTimer.stop();
        whiteTimerLabel.setText("White: ∞");
        blackTimerLabel.setText("Black: ∞");
        highlightCurrentPlayer();
    }

    @FXML
    private void handleCastling() {
        resetAllHighlights();
        selectedOrigin = null;
        board.setupCastlingScenario();
        updateBoardDisplay();
        moveHistory.clear();
        whiteCapturesListView.getItems().clear();
        blackCapturesListView.getItems().clear();
        gameMessagesTextArea.clear();
        currentTurn = "white"; // Assuming it's white who needs to perform the castling
        showAlert("Castling", "Castling scenario set up.\n" +
                "To perform castling, select the king and move it two squares toward the desired rook.");

        unlimitedTime = true;
        if (whiteTimer != null) whiteTimer.stop();
        if (blackTimer != null) blackTimer.stop();
        whiteTimerLabel.setText("White: ∞");
        blackTimerLabel.setText("Black: ∞");
        highlightCurrentPlayer();
    }

    @FXML
    private void handlePawnPromotion() {
        resetAllHighlights();
        if (previousSelectedPane != null) {
            resetPaneColor(previousSelectedPane);
            previousSelectedPane = null;
        }
        selectedOrigin = null;
        board.setupPawnPromotionScenario();
        updateBoardDisplay();
        moveHistory.clear();
        whiteCapturesListView.getItems().clear();
        blackCapturesListView.getItems().clear();
        gameMessagesTextArea.clear();
        currentTurn = "white"; // Assuming it's white who needs to promote
        showAlert("Pawn Promotion", "Pawn Promotion scenario set up.\n" +
                "To promote, move the white pawn from b7 to b8 and choose the piece you want to promote it to.");

        unlimitedTime = true;
        if (whiteTimer != null) whiteTimer.stop();
        if (blackTimer != null) blackTimer.stop();
        whiteTimerLabel.setText("White: ∞");
        blackTimerLabel.setText("Black: ∞");
        highlightCurrentPlayer();
    }

    private void resetAllHighlights() {
        resetHighlightedMoves();
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                StackPane cellPane = getNodeFromGridPane(gridPane, col, row);
                if (cellPane != null) {
                    resetPaneColor(cellPane);
                }
            }
        }
        if (previousSelectedPane != null) {
            resetPaneColor(previousSelectedPane);
            previousSelectedPane = null;
        }
    }

    private void checkGameConditions() {
        if (board.isInCheck(currentTurn)) {
            if (board.isCheckmate(currentTurn)) {
                String message = "Checkmate! " + (currentTurn.equals("white") ? "Black" : "White") + " wins";
                gameMessagesTextArea.appendText(message + "\n");
                resetHighlightedMoves();
                showGameOverDialog(message);
            } else {
                String kingColor = currentTurn.equals("white") ? "White" : "Black";
                gameMessagesTextArea.appendText("Check! " + kingColor + " King is under attack!\n");
                highlightKingInCheck(currentTurn);
            }
        }

        if (board.drownedKing(currentTurn)) {
            String message = "Stalemate. Draw.\n";
            gameMessagesTextArea.appendText(message);
            resetHighlightedMoves();
            showGameOverDialog(message);
        }
        if (board.isInsufficientMaterial()) {
            String message = "Insufficient material. Draw.\n";
            gameMessagesTextArea.appendText(message);
            resetHighlightedMoves();
            showGameOverDialog(message);
        }
        if (board.checkRepetition()) {
            handleRepetitionRule();
        }
        if (board.canClaimDraw()) {
            handleFiftyMoveRule();
        }
    }

    private void highlightKingInCheck(String color) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board.getPiece(row, col);
                if (piece instanceof King && piece.getColor().equals(color)) {
                    StackPane kingPane = getNodeFromGridPane(gridPane, col, row);
                    if (kingPane != null) {
                        Rectangle cellRectangle = getRectangleFromPane(kingPane);
                        if (cellRectangle != null) {
                            cellRectangle.setFill(Color.rgb(255, 69, 0, 0.3));
                        }
                    }
                    return; // Exit the method once the king is found and highlighted
                }
            }
        }
    }

    private void resetKingHighlight(String color) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board.getPiece(row, col);
                if (piece instanceof King && piece.getColor().equals(color)) {
                    StackPane kingPane = getNodeFromGridPane(gridPane, col, row);
                    if (kingPane != null) {
                        resetPaneColor(kingPane);
                    }
                    return; // Exit the method once the king is found and reset
                }
            }
        }
    }


    private void handleCellClick(int row, int col) {
        if (selectedOrigin == null) {
            // Select piece to move
            Piece selectedPiece = board.getPiece(row, col);
            if (selectedPiece != null && selectedPiece.getColor().equals(currentTurn)) {
                selectedOrigin = new int[]{row, col};
                highlightSelectedPiece(row, col);
                highlightValidMoves(row, col);
            }
        } else {
            // Check if the player is clicking on the same selected piece
            if (selectedOrigin[0] == row && selectedOrigin[1] == col) {
                // Deselect the piece
                resetHighlightedMoves();
                if (previousSelectedPane != null) {
                    resetPaneColor(previousSelectedPane);
                    previousSelectedPane = null;
                }
                selectedOrigin = null;
                return; // Exit the method after deselecting
            }

            // Check if the player is selecting a new piece of their color instead of moving the previous one
            Piece newSelectedPiece = board.getPiece(row, col);
            if (newSelectedPiece != null && newSelectedPiece.getColor().equals(currentTurn)) {
                // Clear the previous selection
                resetHighlightedMoves();
                if (previousSelectedPane != null) {
                    resetPaneColor(previousSelectedPane);
                }
                // Select the new piece
                selectedOrigin = new int[]{row, col};
                highlightSelectedPiece(row, col);
                highlightValidMoves(row, col);
                return; // Exit the method to avoid processing as a move
            }

            // Capture the destination piece before making the move
            Piece destinationPieceBeforeMove = board.getPiece(row, col);

            // Capture the symbol of the piece to be moved before moving it
            Piece movedPiece = board.getPiece(selectedOrigin[0], selectedOrigin[1]);
            String pieceSymbol = getPieceSymbol(movedPiece);

            // Possible En Passant:
            // If the move is diagonal from a pawn to an empty square, it could be en passant.
            // The piece captured en passant is located at the origin row and destination column.
            Piece enPassantCapturedPieceBeforeMove = null;
            if (movedPiece instanceof Pawn
                    && destinationPieceBeforeMove == null
                    && Math.abs(col - selectedOrigin[1]) == 1
                    && ((movedPiece.getColor().equals("white") && (row - selectedOrigin[0]) == -1)
                    || (movedPiece.getColor().equals("black") && (row - selectedOrigin[0]) == 1))) {
                enPassantCapturedPieceBeforeMove = board.getPiece(selectedOrigin[0], col);
            }

            // Try to make the move
            MoveResult moveResult = board.movePiece(selectedOrigin[0], selectedOrigin[1], row, col, currentTurn, null);

            if (moveResult.isMoveSuccessful()) {
                // Record the move in the history
                String moveNotation = pieceSymbol + " " + getAlgebraicNotation(selectedOrigin[0], selectedOrigin[1], row, col);
                moveHistory.add(currentTurn + " piece: " + moveNotation);

                // If an enemy piece was captured by a normal capture
                if (destinationPieceBeforeMove != null && !destinationPieceBeforeMove.getColor().equals(currentTurn)) {
                    if (destinationPieceBeforeMove.getColor().equals("white")) {
                        // A white piece was captured
                        whiteCapturesListView.getItems().add(getPieceSymbol(destinationPieceBeforeMove));
                    } else {
                        // A black piece was captured
                        blackCapturesListView.getItems().add(getPieceSymbol(destinationPieceBeforeMove));
                    }
                }

                // Re-obtain the moved piece (now at its new position)
                movedPiece = board.getPiece(row, col);

                // If it was an en passant capture
                if (moveResult.isEnPassantPerformed()) {
                    gameMessagesTextArea.appendText("En passant capture performed.\n");
                    // Add the captured piece in en passant to the corresponding list
                    if (enPassantCapturedPieceBeforeMove != null) {
                        if (enPassantCapturedPieceBeforeMove.getColor().equals("white")) {
                            whiteCapturesListView.getItems().add(getPieceSymbol(enPassantCapturedPieceBeforeMove));
                        } else {
                            blackCapturesListView.getItems().add(getPieceSymbol(enPassantCapturedPieceBeforeMove));
                        }
                    }
                } else if (movedPiece instanceof King && Math.abs(selectedOrigin[1] - col) == 2) {
                    gameMessagesTextArea.appendText("Castling performed.\n");
                }

                // Reset the king's highlight if it was in check
                resetKingHighlight(currentTurn);

                // Update the user interface after the move
                updateBoardDisplay();

                // Change turn
                currentTurn = currentTurn.equals("white") ? "black" : "white";
                highlightCurrentPlayer();

                // Check game conditions
                checkGameConditions();

                if (!unlimitedTime) {
                    if ("white".equals(currentTurn)) {
                        if (blackTimer != null) blackTimer.stop();
                        if (whiteTimer != null) whiteTimer.play();
                    } else {
                        if (whiteTimer != null) whiteTimer.stop();
                        if (blackTimer != null) blackTimer.play();
                    }
                }

            } else if (moveResult.isPromotionNeeded()) {
                // Handle pawn promotion
                Character promotionChoice = promptPromotionChoice();
                if (promotionChoice != null) {
                    // Try the move again with the promotion choice
                    moveResult = board.movePiece(selectedOrigin[0], selectedOrigin[1], row, col, currentTurn, promotionChoice);

                    if (moveResult.isMoveSuccessful()) {
                        gameMessagesTextArea.appendText("Pawn promotion performed.\n");
                        // Log the move with promotion in the history
                        String promotionSymbol = getPromotionSymbol(promotionChoice, currentTurn);
                        String moveNotation = pieceSymbol + " " + getAlgebraicNotation(selectedOrigin[0], selectedOrigin[1], row, col) + " = " + promotionSymbol;
                        moveHistory.add(currentTurn + " piece: " + moveNotation);

                        // If there was a capture during the promotion
                        if (destinationPieceBeforeMove != null && !destinationPieceBeforeMove.getColor().equals(currentTurn)) {
                            if (destinationPieceBeforeMove.getColor().equals("white")) {
                                whiteCapturesListView.getItems().add(getPieceSymbol(destinationPieceBeforeMove));
                            } else {
                                blackCapturesListView.getItems().add(getPieceSymbol(destinationPieceBeforeMove));
                            }
                        }

                        // Reset the king's highlight if it was in check
                        resetKingHighlight(currentTurn);

                        // Update the user interface after the move
                        updateBoardDisplay();

                        // Change turn
                        currentTurn = currentTurn.equals("white") ? "black" : "white";
                        highlightCurrentPlayer();

                        // Check game conditions
                        checkGameConditions();

                        if (!unlimitedTime) {
                            if ("white".equals(currentTurn)) {
                                if (blackTimer != null) blackTimer.stop();
                                if (whiteTimer != null) whiteTimer.play();
                            } else {
                                if (whiteTimer != null) whiteTimer.stop();
                                if (blackTimer != null) blackTimer.play();
                            }
                        }

                    } else {
                        // Show error message
                        showError(moveResult.getErrorMessage());
                    }
                } else {
                    // The user canceled the promotion, revert selection
                    showError("Promotion canceled.");
                }
            } else {
                // Show error message
                showError(moveResult.getErrorMessage());
            }

            // Reset highlights
            if (previousSelectedPane != null) {
                resetPaneColor(previousSelectedPane);
                previousSelectedPane = null;
            }
            resetHighlightedMoves();
            selectedOrigin = null;
        }
    }


    private void handleFiftyMoveRule() {
        // Before showing the Alert, if desired, you can clear the selection.
        resetHighlightedMoves();
        if (previousSelectedPane != null) {
            resetPaneColor(previousSelectedPane);
            previousSelectedPane = null;
        }

        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Fifty-Move Rule");
        alert.setHeaderText("50 moves have been made without captures or pawn moves.");
        alert.setContentText("Do you want to claim a draw under the fifty-move rule?");

        ButtonType buttonTypeYes = new ButtonType("Yes");
        ButtonType buttonTypeNo = new ButtonType("No");
        alert.getButtonTypes().setAll(buttonTypeYes, buttonTypeNo);

        alert.showAndWait().ifPresent(response -> {
            // Once the dialog closes, ensure to clear again.
            resetHighlightedMoves();
            if (previousSelectedPane != null) {
                resetPaneColor(previousSelectedPane);
                previousSelectedPane = null;
            }

            if (response == buttonTypeYes) {
                String message = "Draw declared under the fifty-move rule.";
                gameMessagesTextArea.appendText(message);
                showGameOverDialog(message);
            }
        });
    }


    private void handleRepetitionRule() {
        // Before showing the Alert, clear highlights and selection.
        resetHighlightedMoves();
        if (previousSelectedPane != null) {
            resetPaneColor(previousSelectedPane);
            previousSelectedPane = null;
        }

        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Repetition Rule");
        alert.setHeaderText("The same position has been repeated three times.");
        alert.setContentText("Do you want to claim a draw by repetition?");

        ButtonType buttonTypeYes = new ButtonType("Yes");
        ButtonType buttonTypeNo = new ButtonType("No");
        alert.getButtonTypes().setAll(buttonTypeYes, buttonTypeNo);

        alert.showAndWait().ifPresent(response -> {
            // Once the dialog closes, ensure cleanup again.
            resetHighlightedMoves();
            if (previousSelectedPane != null) {
                resetPaneColor(previousSelectedPane);
                previousSelectedPane = null;
            }

            if (response == buttonTypeYes) {
                String message = "Draw declared by repetition of position.";
                gameMessagesTextArea.appendText(message);
                showGameOverDialog(message);
            }
        });
    }


    /**
     * Method to prompt the user for a promotion choice using a JavaFX dialog window.
     */
    private Character promptPromotionChoice() {
        // Create a choice alert
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Pawn Promotion");
        alert.setHeaderText("The pawn has reached the promotion rank.");
        alert.setContentText("Choose which piece you want to promote to:");
        alert.getDialogPane().getScene().getWindow().setOnCloseRequest(Event::consume);

        // Define promotion options
        ButtonType buttonTypeQueen = new ButtonType("Queen");
        ButtonType buttonTypeRook = new ButtonType("Rook");
        ButtonType buttonTypeBishop = new ButtonType("Bishop");
        ButtonType buttonTypeKnight = new ButtonType("Knight");
        ButtonType buttonTypeCancel = new ButtonType("Cancel", ButtonType.CANCEL.getButtonData());

        alert.getButtonTypes().setAll(buttonTypeQueen, buttonTypeRook, buttonTypeBishop, buttonTypeKnight, buttonTypeCancel);

        // Show the dialog and wait for the user's response
        alert.showAndWait();

        ButtonType result = alert.getResult();
        if (result == buttonTypeQueen) {
            return 'Q';
        } else if (result == buttonTypeRook) {
            return 'R';
        } else if (result == buttonTypeBishop) {
            return 'B';
        } else if (result == buttonTypeKnight) {
            return 'N';
        } else {
            return null; // Cancel promotion
        }
    }

    private String getPromotionSymbol(Character promotionChoice, String color) {
        String symbol = "";
        switch (promotionChoice) {
            case 'Q': symbol = color.equals("white") ? "♛" : "♕"; break;
            case 'R': symbol = color.equals("white") ? "♜" : "♖"; break;
            case 'B': symbol = color.equals("white") ? "♝" : "♗"; break;
            case 'N': symbol = color.equals("white") ? "♞" : "♘"; break;
        }
        return symbol;
    }

    // Convert board coordinates to algebraic chess notation
    private String getAlgebraicNotation(int fromRow, int fromCol, int toRow, int toCol) {
        String[] files = {"a", "b", "c", "d", "e", "f", "g", "h"};
        String from = files[fromCol] + (8 - fromRow);
        String to = files[toCol] + (8 - toRow);
        return from + " → " + to;
    }

    private void showError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Invalid movement");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void createChessBoard() {
        int size = 8;
        double cellSize = 100;

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                Rectangle cell = new Rectangle(cellSize, cellSize);
                cell.setFill((row + col) % 2 == 0 ? Color.rgb(31,41,55) : Color.rgb(55,65,81));

                StackPane cellContainer = new StackPane(cell);
                cellContainer.setUserData(new int[]{row, col});
                gridPane.add(cellContainer, col, row);
            }
        }
    }

    private void setupCellClickHandlers() {
        for (var node : gridPane.getChildren()) {
            if (node instanceof StackPane) {
                node.addEventHandler(MouseEvent.MOUSE_ENTERED, event -> {
                    ((StackPane) node).setCursor(Cursor.HAND);
                });

                node.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
                    StackPane clickedCell = (StackPane) event.getSource();
                    int[] coords = (int[]) clickedCell.getUserData();
                    handleCellClick(coords[0], coords[1]);
                });
            }
        }
    }


    private void updateBoardDisplay() {
        // Clear the current board
        for (var node : gridPane.getChildren()) {
            if (node instanceof StackPane) {
                ((StackPane) node).getChildren().removeIf(child -> child instanceof Text);
            }
        }

        // Reposition the pieces according to the current state of the board
        placeChessPieces();
    }

    private void placeChessPieces() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board.getPiece(row, col);
                if (piece != null) {
                    Text pieceText = new Text(getPieceSymbol(piece));
                    pieceText.setFill(piece.getColor().equals("white") ? Color.WHITE : Color.rgb(192,192,192));
                    pieceText.setFont(Font.font(60));
                    pieceText.getStyleClass().add("piece");
                    StackPane cellContainer = getNodeFromGridPane(gridPane, col, row);
                    if (cellContainer != null) {
                        cellContainer.getChildren().add(pieceText);
                    }
                }
            }
        }
    }

    private String getPieceSymbol(Piece piece) {
        if (piece instanceof Pawn) return piece.getColor().equals("white") ? "♟" :"♙";
        if (piece instanceof Rook) return piece.getColor().equals("white") ?  "♜" : "♖" ;
        if (piece instanceof Knight) return piece.getColor().equals("white") ? "♞" :"♘";
        if (piece instanceof Bishop) return piece.getColor().equals("white") ? "♝" : "♗" ;
        if (piece instanceof Queen) return piece.getColor().equals("white") ?  "♛" : "♕";
        if (piece instanceof King) return piece.getColor().equals("white") ? "♚" : "♔";
        return "";
    }

    // Method to retrieve a specific node from the GridPane
    private StackPane getNodeFromGridPane(GridPane gridPane, int col, int row) {
        for (var node : gridPane.getChildren()) {
            if (GridPane.getColumnIndex(node) == col && GridPane.getRowIndex(node) == row) {
                return (StackPane) node;
            }
        }
        return null;
    }
    private void highlightSelectedPiece(int row, int col) {
        // Get the currently selected cell
        StackPane selectedPane = getNodeFromGridPane(gridPane, col, row);
        if (selectedPane == null) {
            return; // Exit if the cell doesn't exist
        }

        // Reset the color of the previously selected cell
        if (previousSelectedPane != null) {
            resetPaneColor(previousSelectedPane);
        }

        // Highlight the selected cell by changing the color of the internal Rectangle
        Rectangle cellRectangle = getRectangleFromPane(selectedPane);
        if (cellRectangle != null) {
            cellRectangle.setFill(Color.rgb(228, 244, 244, 0.3)); // Change to your preferred color
        }

        // Update the reference to the previously selected cell
        previousSelectedPane = selectedPane;
    }

    /**
     * Retrieves the Rectangle inside a StackPane.
     * @param pane The StackPane from which the Rectangle is extracted.
     * @return The corresponding Rectangle, or null if not found.
     */
    private Rectangle getRectangleFromPane(StackPane pane) {
        for (Node node : pane.getChildren()) {
            if (node instanceof Rectangle) {
                return (Rectangle) node;
            }
        }
        return null;
    }

    /**
     * Resets the background color of a cell to its original color.
     * @param pane The StackPane whose color is being reset.
     */
    private void resetPaneColor(StackPane pane) {
        Integer row = GridPane.getRowIndex(pane);
        Integer col = GridPane.getColumnIndex(pane);
        if (row == null || col == null) return;

        Rectangle cellRectangle = getRectangleFromPane(pane);
        if (cellRectangle == null) return;

        // Determine the original color based on position
        if ((row + col) % 2 == 0) {
            cellRectangle.setFill(Color.rgb(31, 41, 55)); // Light cell color
        } else {
            cellRectangle.setFill(Color.rgb(55, 65, 81)); // Dark cell color
        }
    }

    private void highlightValidMoves(int row, int col) {
        // Get the valid moves from the Board class
        List<int[]> validMoves = board.getValidMoves(row, col, currentTurn);

        String opponentColor = currentTurn.equals("white") ? "black" : "white";

        for (int[] move : validMoves) {
            int destRow = move[0];
            int destCol = move[1];
            StackPane destPane = getNodeFromGridPane(gridPane, destCol, destRow);

            if (destPane != null) {
                Rectangle cellRectangle = getRectangleFromPane(destPane);
                if (cellRectangle != null) {
                    Piece destinationPiece = board.getPiece(destRow, destCol);
                    if (destinationPiece != null && !destinationPiece.getColor().equals(currentTurn)) {
                        // Move involves a capture
                        cellRectangle.setFill(Color.rgb(255, 0, 102, 0.5)); // Color for captures
                    } else {
                        // Normal move: check if the piece will be under attack after the move
                        boolean isVulnerable = board.isCellUnderAttack(destRow, destCol, opponentColor);
                        if (isVulnerable) {
                            // Move leaves the piece vulnerable
                            cellRectangle.setFill(Color.rgb(255, 255, 150, 0.7)); // Yellow with transparency
                        } else {
                            // Safe move
                            cellRectangle.setFill(Color.rgb(150, 255, 150, 0.5)); // Color for valid moves
                        }
                    }
                    highlightedMovePanes.add(destPane); // Save for later reset
                }
            }
        }
    }

    private void resetHighlightedMoves() {
        for (StackPane pane : highlightedMovePanes) {
            resetPaneColor(pane);
        }
        highlightedMovePanes.clear();
    }

    private void handleRestartGameWithArgs(String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Restart Game");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to restart the game?");

        ButtonType buttonTypeYes = new ButtonType("Yes");
        ButtonType buttonTypeNo = new ButtonType("No", ButtonType.CANCEL.getButtonData());

        alert.getButtonTypes().setAll(buttonTypeYes, buttonTypeNo);

        alert.showAndWait().ifPresent(type -> {
            if (type == buttonTypeYes) {
                restartGame();
            } else if (type == buttonTypeNo && !(message.equals(""))) {
                showGameOverDialog(message); // Show the game over dialog again
            }

        });
    }

    @FXML
    private void handleRestartGame() {
        handleRestartGameWithArgs("");
    }

    private void restartGame() {
        // Reset the Board object
        board = new Board();

        // Reset the current turn
        currentTurn = "white";

        // Clear the move history and game messages
        moveHistory.clear();
        gameMessagesTextArea.clear();

        // Reset the selected origin
        selectedOrigin = null;

        // Reset highlights
        resetAllHighlights();
        if (previousSelectedPane != null) {
            resetPaneColor(previousSelectedPane);
            previousSelectedPane = null;
        }

        // Update the board display
        updateBoardDisplay();
        whiteCapturesListView.getItems().clear();
        blackCapturesListView.getItems().clear();

        if (whiteTimer != null) whiteTimer.stop();
        if (blackTimer != null) blackTimer.stop();

        showTimeSelectionDialog();
        startTimers();
    }

    private void showGameOverDialog(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText("Game Ended");
        alert.setContentText(message);

        // Disable the close button
        alert.getDialogPane().getScene().getWindow().setOnCloseRequest(Event::consume);

        ButtonType restartButton = new ButtonType("Restart Game");
        ButtonType exitButton = new ButtonType("Exit Game");
        alert.getButtonTypes().setAll(restartButton, exitButton);

        alert.showAndWait().ifPresent(response -> {
            if (response == restartButton) {
                handleRestartGameWithArgs(message);
            } else if (response == exitButton) {
                // Close the application
                handleEndGameWithArgs(message);
            }
        });
    }

    /**
     * Handles the action of ending the game.
     */
    @FXML
    private void handleEndGame() {
        handleEndGameWithArgs("");
    }
    private void handleEndGameWithArgs(String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("End Game");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to end the game?");

        ButtonType buttonTypeYes = new ButtonType("Yes");
        ButtonType buttonTypeNo = new ButtonType("No", ButtonType.CANCEL.getButtonData());

        alert.getButtonTypes().setAll(buttonTypeYes, buttonTypeNo);

        alert.showAndWait().ifPresent(type -> {
            if (type == buttonTypeYes) {
                endGame();
            } else if (type == buttonTypeNo && !(message.equals(""))) {
                showGameOverDialog(message); //Show the game over dialog again
            }
        });
    }

    /**
     * Ends the game by closing the application.
     */
    private void endGame() {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText(null);
        alert.setContentText("The game has been ended.");
        alert.showAndWait();

        // Close the application
        System.exit(0);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
