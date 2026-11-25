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
 * 兵。每次走一格，过河前只能前进，过河后可以前进或横走。
 */
public class Soldier extends Piece {
    // 楚河汉界
    private static final int RED_RIVER_ROW_MAX = 4;
    private static final int BLACK_RIVER_ROW_MIN = 5;

    /**
     * 创建一个兵（卒）。
     *
     * @param isRed 若为 true 表示属于红方
     */
    public Soldier(boolean isRed) {
        super(isRed ? "兵" : "卒", isRed);
    }

    /**
     * 校验兵的走法几何。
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
        int stepRow = isRed ? -1 : 1;
        if (toRow == fromRow + stepRow && toCol == fromCol) {
            return true;
        }
        if (toRow == fromRow && Math.abs(toCol - fromCol) == 1) {
            return isRed ? fromRow <= RED_RIVER_ROW_MAX : fromRow >= BLACK_RIVER_ROW_MIN;
        }
        return false;
    }
}
