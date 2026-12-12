package il.cshaifasweng.OCSFMediatorExample.server;

import java.util.Random;

public class TicTacToeGame {

    private final String[][] board;
    private String currentTurn;
    private boolean gameOver;

    public TicTacToeGame() {
        board = new String[3][3];

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = "";
            }
        }

        Random random = new Random();
        currentTurn = random.nextBoolean() ? "X" : "O";
        gameOver = false;
    }

    public boolean makeMove(int row, int col, String symbol) {

        if (gameOver || !currentTurn.equals(symbol)) {
            return false;
        }

        if (row < 0 || row >= 3 || col < 0 || col >= 3) {
            return false;
        }

        if (!board[row][col].isEmpty()) {
            return false;
        }

        board[row][col] = symbol;

        if (checkWinner(symbol) || isDraw()) {
            gameOver = true;
        } else {
            currentTurn = currentTurn.equals("X") ? "O" : "X";
        }

        return true;
    }

    public boolean checkWinner(String symbol) {

        for (int i = 0; i < 3; i++) {

            if (board[i][0].equals(symbol) &&
                    board[i][1].equals(symbol) &&
                    board[i][2].equals(symbol)) {
                return true;
            }

            if (board[0][i].equals(symbol) &&
                    board[1][i].equals(symbol) &&
                    board[2][i].equals(symbol)) {
                return true;
            }
        }

        if (board[0][0].equals(symbol) &&
                board[1][1].equals(symbol) &&
                board[2][2].equals(symbol)) {
            return true;
        }

        return board[0][2].equals(symbol) &&
                board[1][1].equals(symbol) &&
                board[2][0].equals(symbol);
    }

    public boolean isDraw() {

        if (checkWinner("X") || checkWinner("O")) {
            return false;
        }

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j].isEmpty()) {
                    return false;
                }
            }
        }

        return true;
    }

    public String[][] getBoard() {
        String[][] copy = new String[3][3];

        for (int i = 0; i < 3; i++) {
            copy[i] = board[i].clone();
        }

        return copy;
    }

    public String getCurrentTurn() {
        return currentTurn;
    }

    public boolean isGameOver() {
        return gameOver;
    }
}
