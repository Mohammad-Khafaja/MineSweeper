package com.khafaja;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

    private static final int ROWS = 9;
    private static final int COLUMNS = 9;
    private static final int MINE_COUNT = 10;

    private Board board;
    private Button[][] buttons;
    private Label statusLabel;
    private Label mineCounterLabel;
    private boolean minesPlaced;
    private boolean gameFinished;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        board = new Board(ROWS, COLUMNS, MINE_COUNT);
        buttons = new Button[ROWS][COLUMNS];

        Label titleLabel = new Label("💣 MineSweeper");
        titleLabel.getStyleClass().add("game-title");

        statusLabel = new Label();
        showStatus("Klicka på en ruta för att börja.", "ready-status");

        mineCounterLabel = new Label();
        mineCounterLabel.getStyleClass().add("counter-label");
        updateMineCounter();

        Button newGameButton = new Button("↻  Nytt spel");
        newGameButton.setId("new-game-button");
        newGameButton.setOnAction(event -> startNewGame());

        GridPane gridPane = createGridPane();

        VBox topArea = new VBox(
                9,
                titleLabel,
                statusLabel,
                mineCounterLabel,
                newGameButton
        );
        topArea.getStyleClass().add("top-panel");

        BorderPane root = new BorderPane();
        root.getStyleClass().add("game-root");
        root.setTop(topArea);
        root.setCenter(gridPane);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(
                getClass()
                        .getResource("/minesweeper.css")
                        .toExternalForm()
        );

        stage.setTitle("MineSweeper");
        stage.setScene(scene);
        stage.show();
    }

    private GridPane createGridPane() {
        GridPane gridPane = new GridPane();
        gridPane.getStyleClass().add("board-grid");
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setHgap(3);
        gridPane.setVgap(3);

        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                Button button = new Button();
                button.setPrefSize(42, 42);
                button.getStyleClass().add("cell-button");

                int buttonRow = row;
                int buttonColumn = column;

                button.setOnAction(event ->
                        handleSquareClick(buttonRow, buttonColumn)
                );

                button.setOnMouseClicked(event -> {
                    if (event.getButton() == MouseButton.SECONDARY) {
                        handleFlagClick(buttonRow, buttonColumn);
                        event.consume();
                    }
                });

                buttons[row][column] = button;
                gridPane.add(button, column, row);
            }
        }

        return gridPane;
    }

    private void handleSquareClick(int row, int column) {
        if (gameFinished) {
            return;
        }

        Square square = board.getSquare(row, column);

        if (square.isRevealed() || square.isFlagged()) {
            return;
        }

        if (!minesPlaced) {
            board.placeMines(row, column);
            board.calculateNearbyMines();
            minesPlaced = true;
        }

        if (square.hasMine()) {
            square.setRevealed(true);
            gameFinished = true;
            showStatus("Game Over! Du träffade en mina.", "lost-status");
            showAllMines();
        } else {
            board.reveal(square);

            if (board.hasWon()) {
                gameFinished = true;
                showStatus("Du vann!", "won-status");
            } else {
                showStatus("Spelet pågår.", "playing-status");
            }
        }

        updateButtons();
    }

    private void handleFlagClick(int row, int column) {
        if (gameFinished) {
            return;
        }

        Square square = board.getSquare(row, column);

        if (square.isRevealed()) {
            return;
        }

        square.setFlagged(!square.isFlagged());

        updateMineCounter();
        updateButtons();
    }

    private void startNewGame() {
        board.newGame();
        minesPlaced = false;
        gameFinished = false;

        showStatus("Klicka på en ruta för att börja.", "ready-status");
        updateMineCounter();
        updateButtons();
    }

    private void showStatus(String message, String styleClass) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().setAll("status-label", styleClass);
    }

    private void updateMineCounter() {
        int flagsPlaced = 0;

        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                if (board.getSquare(row, column).isFlagged()) {
                    flagsPlaced++;
                }
            }
        }

        int remainingMines = board.getMineCount() - flagsPlaced;
        mineCounterLabel.setText("🚩 Minor kvar: " + remainingMines);
    }

    private void showAllMines() {
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                Square square = board.getSquare(row, column);

                if (square.hasMine()) {
                    square.setRevealed(true);
                }
            }
        }
    }

    private void updateButtons() {
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                Square square = board.getSquare(row, column);
                Button button = buttons[row][column];

                button.getStyleClass().setAll("cell-button");

                if (square.isRevealed()) {
                    if (square.hasMine()) {
                        button.setText("💣");
                        button.getStyleClass().add("mine-cell");
                    } else {
                        int nearbyMines = square.getNearbyMines();

                        if (nearbyMines > 0) {
                            button.setText(String.valueOf(nearbyMines));
                            button.getStyleClass().add("opened-cell");
                            button.getStyleClass().add(
                                    "number-" + nearbyMines
                            );
                        } else {
                            button.setText("");
                            button.getStyleClass().add("opened-cell");
                        }
                    }
                } else if (square.isFlagged()) {
                    button.setText("🚩");
                    button.getStyleClass().add("flagged-cell");
                } else {
                    button.setText("");
                }

                button.setDisable(square.isRevealed() || gameFinished);
            }
        }
    }
}