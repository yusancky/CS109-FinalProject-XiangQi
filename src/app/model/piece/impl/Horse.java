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
 * 傌。每次走日字，且不能蹩脚。
 */
public class Horse extends Piece {
    /**
     * 创建一个傌（馬）。
     *
     * @param isRed 若为 true 表示属于红方
     */
    public Horse(boolean isRed) {
        super(isRed ? "傌" : "馬", isRed);
    }

    /**
     * 校验傌的走法几何。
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
        int dRow = Math.abs(toRow - fromRow);
        int dCol = Math.abs(toCol - fromCol);
        if (dRow * dCol != 2) {
            return false;
        }
        return dRow == 1 ? board.getPieceAt(fromRow, (fromCol + toCol) / 2) == null : board.getPieceAt((fromRow + toRow) / 2, fromCol) == null;
    }
}
