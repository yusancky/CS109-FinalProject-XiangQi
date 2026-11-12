package app.model.piece.impl;

import app.model.Board;
import app.model.piece.Piece;

/**
 * 帥。每次平走一格，且必须停留在己方九宫内。
 */
public class General extends Piece {

    // 九宫边界
    private static final int PALACE_COL_MIN = 3;
    private static final int PALACE_COL_MAX = 5;
    private static final int RED_PALACE_ROW_MIN = 7;
    private static final int RED_PALACE_ROW_MAX = 9;
    private static final int BLACK_PALACE_ROW_MIN = 0;
    private static final int BLACK_PALACE_ROW_MAX = 2;

    /**
     * 创建一个帥（將）。
     *
     * @param isRed 若为 true 表示属于红方
     */
    public General(boolean isRed) {
        super(isRed ? "帥" : "將", isRed);
    }

    /**
     * 校验帥的走法几何。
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
        if (dRow > 1
                || dCol > 1
                || (dRow == 1 && dCol == 1)) {
            return false;
        }

        if (toCol < PALACE_COL_MIN || toCol > PALACE_COL_MAX) {
            return false;
        }

        return toRow >= (isRed() ? RED_PALACE_ROW_MIN : BLACK_PALACE_ROW_MIN) && toRow <= (isRed() ? RED_PALACE_ROW_MAX : BLACK_PALACE_ROW_MAX);
    }
}
