package com.khafaja;

public class Square {

    private final int row;
    private final int column;

    private boolean mine;
    private boolean revealed;
    private boolean flagged;
    private int nearbyMines;

    public Square(int row, int column) {
        this.row = row;
        this.column = column;
        this.mine = false;
        this.revealed = false;
        this.flagged = false;
        this.nearbyMines = 0;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public boolean hasMine() {
        return mine;
    }

    public void setMine(boolean mine) {
        this.mine = mine;
    }

    public boolean isRevealed() {
        return revealed;
    }

    public void setRevealed(boolean revealed) {
        this.revealed = revealed;
    }

    public boolean isFlagged() {
        return flagged;
    }

    public void setFlagged(boolean flagged) {
        this.flagged = flagged;
    }

    public int getNearbyMines() {
        return nearbyMines;
    }

    public void setNearbyMines(int nearbyMines) {
        this.nearbyMines = nearbyMines;
    }
}