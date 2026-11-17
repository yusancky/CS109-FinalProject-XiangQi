package app.model;

import app.model.piece.Piece;
import app.model.piece.impl.Advisor;
import app.model.piece.impl.Cannon;
import app.model.piece.impl.Chariot;
import app.model.piece.impl.Elephant;
import app.model.piece.impl.General;
import app.model.piece.impl.Horse;
import app.model.piece.impl.Soldier;

/**
 * 维护棋盘状态，提供走子的校验与执行。每枚棋子存储在一个按（行，列）索引的二维数组中。
 */
public class Board {
    private boolean isRedTurn = true;
    private boolean isGeneralDead = false;

    public boolean getTurn() {
        return isRedTurn;
    }

    // 棋盘尺寸（交叉点数量）
    public static final int ROWS = 10;
    public static final int COLS = 9;
    // 棋子存储，按 [行][列] 索引
    private final Piece[][] pieces = new Piece[ROWS][COLS];

    /**
     * 创建棋盘并摆放初始棋子。
     */
    public Board() {
        initializePieces();
    }

    /**
     * 摆放起始棋子。
     */
    private void initializePieces() {
        pieces[0][0] = new Chariot(false);
        pieces[0][1] = new Horse(false);
        pieces[0][2] = new Elephant(false);
        pieces[0][3] = new Advisor(false);
        pieces[0][4] = new General(false);
        pieces[0][5] = new Advisor(false);
        pieces[0][6] = new Elephant(false);
        pieces[0][7] = new Horse(false);
        pieces[0][8] = new Chariot(false);
        pieces[2][1] = new Cannon(false);
        pieces[2][7] = new Cannon(false);
        pieces[3][0] = new Soldier(false);
        pieces[3][2] = new Soldier(false);
        pieces[3][4] = new Soldier(false);
        pieces[3][6] = new Soldier(false);
        pieces[3][8] = new Soldier(false);
        pieces[6][0] = new Soldier(true);
        pieces[6][2] = new Soldier(true);
        pieces[6][4] = new Soldier(true);
        pieces[6][6] = new Soldier(true);
        pieces[6][8] = new Soldier(true);
        pieces[7][1] = new Cannon(true);
        pieces[7][7] = new Cannon(true);
        pieces[9][0] = new Chariot(true);
        pieces[9][1] = new Horse(true);
        pieces[9][2] = new Elephant(true);
        pieces[9][3] = new Advisor(true);
        pieces[9][4] = new General(true);
        pieces[9][5] = new Advisor(true);
        pieces[9][6] = new Elephant(true);
        pieces[9][7] = new Horse(true);
        pieces[9][8] = new Chariot(true);
    }

    /**
     * 判断给定坐标是否在棋盘范围内。
     *
     * @param row 行索引
     * @param col 列索引
     * @return 若坐标合法则返回 true
     */
    public boolean isInside(int row, int col) {
        return row >= 0
                && row < ROWS
                && col >= 0
                && col < COLS;
    }

    /**
     * 返回指定坐标上的棋子；若为空或越界则返回 null。
     *
     * @param row 行索引
     * @param col 列索引
     * @return （row, col）处的棋子，或 null
     */
    public Piece getPieceAt(int row, int col) {
        if (!isInside(row, col)) {
            return null;
        }
        return pieces[row][col];
    }

    public boolean isGeneralFacing() {
        int redRow = -1;
        int redCol = -1;
        int blackRow = -1;
        int blackCol = -1;
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                Piece p = pieces[i][j];
                if (p instanceof General) {
                    if (p.isRed()) {
                        redRow = i;
                        redCol = j;
                    } else {
                        blackRow = i;
                        blackCol = j;
                    }
                }
            }
        }
        if (redRow == -1 | blackRow == -1) {
            isGeneralDead = true;
        }
        if (redCol == blackCol) {
            for (int i = blackRow + 1; i < redRow; i++) {
                if (getPieceAt(i, redCol) != null) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    public boolean isGameOver() {
        return isGeneralDead;
    }

    /**
     * 校验并在合法时执行一次走子：将走法几何校验委托给棋子，然后更新棋盘数组。
     *
     * @param fromRow 起点行
     * @param fromCol 起点列
     * @param toRow   终点行
     * @param toCol   终点列
     * @return 若走子已执行则返回 true
     */
    public boolean tryMove(int fromRow, int fromCol, int toRow,
                           int toCol) {
        if (isGameOver()) {
            return false;
        }
        if (!isInside(fromRow, fromCol) || !isInside(toRow, toCol)) {
            return false;
        }
        if (fromRow == toRow && fromCol == toCol) {
            return false;
        }
        Piece piece = getPieceAt(fromRow, fromCol);
        if (piece == null) {
            return false;
        }
        if (piece.isRed() != isRedTurn) {
            return false;
        }
        // 己方占用已由 Piece.canMove 内部统一拦截，敌方棋子此处允许吃子。
        if (!piece.canMove(this, fromRow, fromCol, toRow, toCol)) {
            return false;
        }
        Piece eatenPiece = pieces[toRow][toCol];
        pieces[fromRow][fromCol] = null;
        pieces[toRow][toCol] = piece;
        if (isGeneralFacing()) {
            pieces[fromRow][fromCol] = piece;
            pieces[toRow][toCol] = eatenPiece;
            return false;
        }
        isRedTurn = !isRedTurn;
        return true;
    }
}
