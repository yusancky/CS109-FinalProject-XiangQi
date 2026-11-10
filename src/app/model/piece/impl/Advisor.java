package app.model.piece.impl;

import app.model.Board;
import app.model.piece.Piece;

/**
 * 红仕。它每次斜走一格，且必须停留在红方九宫内。
 */
public class Advisor extends Piece {

    // 红方九宫边界
    private static final int PALACE_COL_MIN = 3;
    private static final int PALACE_COL_MAX = 5;
    private static final int RED_PALACE_ROW_MIN = 7;
    private static final int RED_PALACE_ROW_MAX = 9;

    /**
     * 创建一个红仕。
     */
    public Advisor() {
        super("仕", true);
    }

    /**
     * 校验红仕的走法几何：恰好斜走一格，且停留在红方九宫内。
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

        // TODO: 补齐黑方棋子的行判断。
        return toRow >= RED_PALACE_ROW_MIN && toRow <= RED_PALACE_ROW_MAX;
    }
}
