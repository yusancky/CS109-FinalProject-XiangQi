/*
 * Copyright 2026 T68 Xiangqi contributors
 *
 * Licensed under the MIT License. See the LICENSE file in this directory.
 */
package app.util.notation;

import app.model.Board;
import app.model.piece.Piece;
import app.model.piece.impl.Advisor;
import app.model.piece.impl.Cannon;
import app.model.piece.impl.Chariot;
import app.model.piece.impl.Elephant;
import app.model.piece.impl.General;
import app.model.piece.impl.Horse;
import app.model.piece.impl.Soldier;

/**
 * Formats Xiangqi moves using traditional Chinese file notation.
 */
public final class MoveNotation {
    private static final String[] CHINESE_NUMERALS = {
        "一", "二", "三", "四", "五", "六", "七", "八", "九"
    };

    private MoveNotation() {}

    /**
     * Formats a move using the board position before the move is applied.
     */
    public static String of(Piece[][] board, int fromRow, int fromCol,
            int toRow, int toCol) {
        Piece piece = board[fromRow][fromCol];
        if (piece == null) {
            throw new IllegalArgumentException("No piece at the move's origin");
        }

        boolean red = piece.isRed;
        String mark = sameFileMark(board, piece, fromCol, fromRow, red);
        String pieceName = pieceName(piece);
        String head = mark == null
                ? pieceName + fileNumber(red, fromCol)
                : mark + pieceName;

        String action;
        String number;
        if (toRow == fromRow) {
            action = "平";
            number = fileNumber(red, toCol);
        } else {
            boolean forward = red ? toRow < fromRow : toRow > fromRow;
            action = forward ? "进" : "退";
            if (piece instanceof Horse || piece instanceof Elephant
                    || piece instanceof Advisor) {
                number = fileNumber(red, toCol);
            } else {
                number = numeral(red, Math.abs(toRow - fromRow));
            }
        }
        return head + action + number;
    }

    private static String pieceName(Piece piece) {
        if (piece instanceof General) {
            return piece.isRed ? "帅" : "将";
        }
        if (piece instanceof Advisor) {
            return piece.isRed ? "仕" : "士";
        }
        if (piece instanceof Elephant) {
            return piece.isRed ? "相" : "象";
        }
        if (piece instanceof Horse) {
            return "马";
        }
        if (piece instanceof Chariot) {
            return "车";
        }
        if (piece instanceof Cannon) {
            return "炮";
        }
        if (piece instanceof Soldier) {
            return piece.isRed ? "兵" : "卒";
        }
        throw new IllegalArgumentException("Unsupported Xiangqi piece: " + piece.getClass());
    }

    private static String fileNumber(boolean red, int col) {
        return numeral(red, red ? Board.COLS - col : col + 1);
    }

    private static String numeral(boolean red, int number) {
        if (number < 1 || number > CHINESE_NUMERALS.length) {
            throw new IllegalArgumentException("Invalid notation number: " + number);
        }
        return red ? CHINESE_NUMERALS[number - 1] : String.valueOf(number);
    }

    private static String sameFileMark(Piece[][] board, Piece piece,
            int col, int row, boolean red) {
        int count = 0;
        int order = 0;
        for (int currentRow = 0; currentRow < Board.ROWS; currentRow++) {
            Piece candidate = board[currentRow][col];
            if (samePiece(candidate, piece)) {
                if (red && currentRow < row || !red && currentRow > row) {
                    order++;
                }
                count++;
            }
        }
        if (count < 2) {
            return null;
        }

        if (count == 2) {
            return order == 0 ? "前" : "后";
        }
        if (count == 3) {
            return order == 0 ? "前" : order == 1 ? "中" : "后";
        }
        return order < CHINESE_NUMERALS.length
                ? CHINESE_NUMERALS[order]
                : "末";
    }

    private static boolean samePiece(Piece first, Piece second) {
        return first != null
                && first.isRed == second.isRed
                && first.getClass() == second.getClass();
    }
}
