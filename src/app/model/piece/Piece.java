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

package app.model.piece;

import app.model.Board;

/**
 * 所有棋子的抽象基类。棋子保存名称与所属方信息；其位置由它在棋盘棋子数组中的下标隐含表示。
 */
public abstract class Piece {
    public final String name;
    public final boolean isRed;

    /**
     * 创建一个具有给定名称与所属方的棋子。
     *
     * @param name  棋子的显示名称
     * @param isRed 若为 true 表示属于红方
     */
    protected Piece(String name, boolean isRed) {
        this.name = name;
        this.isRed = isRed;
    }

    /**
     * 判断本棋子是否可以移动到目标位置。通用规则（不能落在己方棋子上）在此统一处理，具体的走法几何交由子类通过 {@link #canReach} 实现。
     *
     * @param board   棋盘模型
     * @param fromRow 起点行
     * @param fromCol 起点列
     * @param toRow   终点行
     * @param toCol   终点列
     * @return 若允许移动则返回 true
     */
    public final boolean canMove(Board board, int fromRow, int fromCol,
            int toRow, int toCol) {
        Piece target = board.getPieceAt(toRow, toCol);
        if (target != null && target.isRed == this.isRed) {
            return false;
        }
        return canReach(board, fromRow, fromCol, toRow, toCol);
    }

    /**
     * 判断本棋子的局部走法几何是否合法（不含己方占用判定）。
     *
     * @param board   棋盘模型
     * @param fromRow 起点行
     * @param fromCol 起点列
     * @param toRow   终点行
     * @param toCol   终点列
     * @return 若走法几何合法则返回 true
     */
    protected abstract boolean canReach(Board board, int fromRow, int fromCol,
            int toRow, int toCol);
}
