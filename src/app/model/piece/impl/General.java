package app.model.piece.impl;

import app.model.Board;
import app.model.piece.Piece;

/**
 * 红帅。其走子规则尚未实现，因此当前不能移动。
 */
public class General extends Piece {

    /**
     * 创建一个红帅。
     */
    public General() {
        super("帅", true);
    }

    /**
     * 判断红帅的走法几何是否合法。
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
        // TODO: 实现帅的走子规则。
        return false;
    }
}
