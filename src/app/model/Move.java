/**
 * Copyright 2026 yusancky
 * Copyright 2026 li-ziliu
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package app.model;

import app.model.piece.Piece;
import app.model.piece.impl.Advisor;
import app.model.piece.impl.Elephant;
import app.model.piece.impl.Horse;

/**
 * 一次走子的起点、终点和走子棋子。记谱与存档编码由 Move 自己生成。
 */
public final class Move {
    public final int fromRow;
    public final int fromCol;
    public final int toRow;
    public final int toCol;
    public final Piece movingPiece;

    /**
     * 创建玩家或引擎提交的走子；这类走子还没有关联棋子。
     */
    public Move(int fromRow, int fromCol, int toRow,
                int toCol) {
        this(fromRow, fromCol, toRow, toCol, null);
    }

    /**
     * 创建带走子棋子的走子，用于棋谱记录与存档编码。
     */
    public Move(int fromRow, int fromCol, int toRow,
                int toCol, Piece movingPiece) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.movingPiece = movingPiece;
    }

    public int toInt() {
        if (movingPiece == null) {
            throw new IllegalStateException("走子尚未关联棋子，无法编码存档走法。");
        }
        return (movingPiece.isRed ? 1 : -1) * (((fromRow * 10 + fromCol) * 10 + toRow) * 10 + toCol);
    }

    @Override
    public String toString() {
        if (movingPiece == null) {
            return "??";
        }
        String name = notationName(movingPiece);
        String fromFile = fileNumber(fromCol, movingPiece.isRed);
        if (toRow == fromRow) {
            return name + fromFile + "平" + fileNumber(toCol, movingPiece.isRed);
        }
        boolean forward = movingPiece.isRed ? toRow < fromRow : toRow > fromRow;
        String number = usesTargetFile(movingPiece) ? fileNumber(toCol, movingPiece.isRed) : numeral(Math.abs(toRow - fromRow), movingPiece.isRed);
        return name + fromFile + (forward ? "进" : "退") + number;
    }

    private static boolean usesTargetFile(Piece piece) {
        return piece instanceof Advisor || piece instanceof Elephant || piece instanceof Horse;
    }

    private static String notationName(Piece piece) {
        return switch (piece.name) {
            case "帥" -> "帅";
            case "將" -> "将";
            case "傌", "馬" -> "马";
            case "俥", "車" -> "车";
            case "砲" -> "炮";
            default -> piece.name;
        };
    }

    private static String fileNumber(int col, boolean red) {
        return numeral(red ? Board.COLS - col : col + 1, red);
    }

    private static String numeral(int value, boolean red) {
        if (value < 1 || value > 9) {
            return "?";
        }
        return red ? new String[] {"一", "二", "三", "四", "五", "六",
                "七", "八", "九"}[value - 1]
                : Integer.toString(value);
    }
}
