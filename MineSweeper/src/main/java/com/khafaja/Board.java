package com.khafaja;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Board {

    private final int rows;
    private final int columns;
    private final int mineCount;
    private final Square[][] squares;

    public Board(int rows, int columns, int mineCount) {
        if (rows <= 0 || columns <= 0) {
            throw new IllegalArgumentException(
                    "Spelplanen måste ha minst en rad och en kolumn."
            );
        }

        if (mineCount < 0 || mineCount >= rows * columns) {
            throw new IllegalArgumentException(
                    "Antalet minor måste vara minst 0 och färre än antalet rutor."
            );
        }

        this.rows = rows;
        this.columns = columns;
        this.mineCount = mineCount;
        this.squares = new Square[rows][columns];

        createSquares();
    }

    private void createSquares() {
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                squares[row][column] = new Square(row, column);
            }
        }
    }

    public void newGame() {
        createSquares();
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public int getMineCount() {
        return mineCount;
    }

    public Square getSquare(int row, int column) {
        return squares[row][column];
    }

    public List<Square> getAdjacentSquares(int row, int column) {
        List<Square> adjacentSquares = new ArrayList<>();

        for (int nearbyRow = row - 1; nearbyRow <= row + 1; nearbyRow++) {
            for (int nearbyColumn = column - 1;
                 nearbyColumn <= column + 1;
                 nearbyColumn++) {

                boolean isCurrentSquare =
                        nearbyRow == row && nearbyColumn == column;

                boolean isInsideBoard =
                        nearbyRow >= 0 && nearbyRow < rows
                                && nearbyColumn >= 0 && nearbyColumn < columns;

                if (!isCurrentSquare && isInsideBoard) {
                    adjacentSquares.add(squares[nearbyRow][nearbyColumn]);
                }
            }
        }

        return adjacentSquares;
    }

    public void placeMines(int safeRow, int safeColumn) {
        Random random = new Random();
        int minesPlaced = 0;

        while (minesPlaced < mineCount) {
            int row = random.nextInt(rows);
            int column = random.nextInt(columns);

            boolean isSafeSquare = row == safeRow && column == safeColumn;
            Square square = squares[row][column];

            if (!isSafeSquare && !square.hasMine()) {
                square.setMine(true);
                minesPlaced++;
            }
        }
    }

    public void calculateNearbyMines() {
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                Square square = squares[row][column];
                int mineCounter = 0;

                for (Square adjacent : getAdjacentSquares(row, column)) {
                    if (adjacent.hasMine()) {
                        mineCounter++;
                    }
                }

                square.setNearbyMines(mineCounter);
            }
        }
    }

    public void reveal(Square square) {
        if (square.isRevealed() || square.isFlagged()) {
            return;
        }

        square.setRevealed(true);

        if (square.getNearbyMines() == 0) {
            List<Square> adjacentSquares =
                    getAdjacentSquares(square.getRow(), square.getColumn());

            for (Square adjacent : adjacentSquares) {
                reveal(adjacent);
            }
        }
    }

    public boolean hasWon() {
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                Square square = squares[row][column];

                if (!square.hasMine() && !square.isRevealed()) {
                    return false;
                }
            }
        }

        return true;
    }
}