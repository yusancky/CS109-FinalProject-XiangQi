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
        int stepRow = isRed() ? -1 : 1;
        if (toRow == fromRow + stepRow && toCol == fromCol) {
            return true;
        }
        if (toRow == fromRow && Math.abs(toCol - fromCol) == 1) {
            return isRed() ? fromRow <= RED_RIVER_ROW_MAX : fromRow >= BLACK_RIVER_ROW_MIN;
        }
        return false;
    }
}
