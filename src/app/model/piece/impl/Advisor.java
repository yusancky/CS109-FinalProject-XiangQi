package app.model.piece.impl;

import app.model.Board;
import app.model.piece.Piece;

/**
 * 仕。每次斜走一格，且必须停留在己方九宫内。
 */
public class Advisor extends Piece {

    // 九宫边界
    private static final int PALACE_COL_MIN = 3;
    private static final int PALACE_COL_MAX = 5;
    private static final int RED_PALACE_ROW_MIN = 7;
    private static final int RED_PALACE_ROW_MAX = 9;
    private static final int BLACK_PALACE_ROW_MIN = 0;
    private static final int BLACK_PALACE_ROW_MAX = 2;

    /**
     * 创建一个仕（士）。
     *
     * @param isRed 若为 true 表示属于红方
     */
    public Advisor(boolean isRed) {
        super(isRed ? "仕" : "士", isRed);
    }

    /**
     * 校验仕的走法几何：恰好斜走一格，且停留在己方九宫内。
     *
     * @param board   棋盘模型
     * @param fromRow 起点行
     * @param fromCol 起点列
     * @param toRow   终点行
     * @param toCol   终点列
     * @return 若走法几何合法则返回 true
     */
    @Override
    protected boolean canReach(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        if (Math.abs(toRow - fromRow) != 1 || Math.abs(toCol - fromCol) != 1) {
            return false;
        }

        if (toCol < PALACE_COL_MIN || toCol > PALACE_COL_MAX) {
            return false;
        }

        return toRow >= (isRed() ? RED_PALACE_ROW_MIN : BLACK_PALACE_ROW_MIN)
                && toRow <= (isRed() ? RED_PALACE_ROW_MAX : BLACK_PALACE_ROW_MAX);
    }
}
