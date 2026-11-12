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
        if (!(((dRow == 2) && (dCol == 1))
                || ((dRow == 1) && (dCol == 2)))) {
            return false;
        }
        return dRow == 1 ? board.getPieceAt(fromRow, (fromCol + toCol) / 2) == null : board.getPieceAt((fromRow + toRow) / 2, fromCol) == null;
    }
}
