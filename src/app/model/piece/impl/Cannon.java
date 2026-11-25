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

package app.model.piece.impl;

import app.model.Board;
import app.model.piece.Piece;

/**
 * 炮。每次走直线，非吃子时不能隔子，吃子时隔且只隔一颗棋子。
 */
public class Cannon extends Piece {
    /**
     * 创建一个炮（砲）。
     *
     * @param isRed 若为 true 表示属于红方
     */
    public Cannon(boolean isRed) {
        super(isRed ? "炮" : "砲", isRed);
    }

    /**
     * 校验炮的走法几何。
     *
     * @param board   棋盘模型
     * @param fromRow 起点行
     * @param fromCol 起点列
     * @param toRow   终点行
     * @param toCol   终点列
     * @return 若走法几何合法则返回 true
     */
    @Override
    protected boolean canReach(Board board, int fromRow, int fromCol,
            int toRow, int toCol) {
        if ((toRow != fromRow) && (toCol != fromCol)) {
            return false;
        }
        int count = 0;
        if (toRow == fromRow) {
            int step = toCol > fromCol ? 1 : -1;
            for (int col = fromCol + step; col != toCol; col += step) {
                if (board.getPieceAt(fromRow, col) != null) {
                    count++;
                }
            }
        }
        if (toCol == fromCol) {
            int step = toRow > fromRow ? 1 : -1;
            for (int row = fromRow + step; row != toRow; row += step) {
                if (board.getPieceAt(row, fromCol) != null) {
                    count++;
                }
            }
        }
        return count == ((board.getPieceAt(toRow, toCol) == null) ? 0 : 1);
    }
}
