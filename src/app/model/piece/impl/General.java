package app.model.piece.impl;

import app.model.Board;
import app.model.piece.Piece;

/**
 * 将。其走子规则尚未实现，因此当前不能移动。
 */
public class General extends Piece {

    /**
     * 创建一个将（帅）。
     *
     * @param isRed 若为 true 表示属于红方
     */
    public General(boolean isRed) {
        super(isRed ? "将" : "帅", isRed);
    }

    /**
     * 校验将的走法几何。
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
        // TODO: 实现将的走子规则。
        return false;
    }
}
