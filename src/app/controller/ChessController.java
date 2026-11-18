package app.controller;

import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.SwingUtilities;

import app.model.Board;
import app.model.piece.Piece;
import app.view.BoardPanel;

/**
 * 将棋盘上的鼠标点击转换为选子与走子操作。它记录当前选中的棋子，并请求棋盘对走子进行校验与执行。
 */
public class ChessController extends MouseAdapter {
    // 未选中任何棋子时使用的哨兵值
    private static final int NO_SELECTION = -1;
    private final Board board;
    private final BoardPanel boardPanel;
    private int selectedRow = NO_SELECTION;
    private int selectedCol = NO_SELECTION;

    /**
     * 创建一个绑定到指定棋盘与视图的控制器。
     *
     * @param board      棋盘模型
     * @param boardPanel 用于命中测试与渲染的棋盘视图
     */
    public ChessController(Board board, BoardPanel boardPanel) {
        this.board = board;
        this.boardPanel = boardPanel;
    }

    /**
     * 处理鼠标点击事件：忽略非左键点击，将点击位置映射到棋盘交叉点，并委托给 {@link #handleClick(int, int)} 处理。
     *
     * @param event 鼠标事件
     */
    @Override
    public void mouseClicked(MouseEvent event) {
        if (!SwingUtilities.isLeftMouseButton(event)) {
            return;
        }
        if (board.isGameOver()) {
            return;
        }
        Point hit = boardPanel.getIntersectionAt(event.getX(), event.getY());
        if (hit != null) {
            int col = hit.x;
            int row = hit.y;
            handleClick(row, col);
        }
    }

    /**
     * 计算当前选中棋子的全部可执行落点。与执行共用 {@link Board#isLegalMove}，保证高亮点与实际接受的走法一致。
     */
    private void highlightValidPositions(int row, int col) {
        ArrayList<Point> validPositions = new ArrayList<Point>();
        for (int i = 0; i < Board.ROWS; i++) {
            for (int j = 0; j < Board.COLS; j++) {
                if (board.isLegalMove(row, col, i, j)) {
                    validPositions.add(new Point(i, j));
                }
            }
        }
        boardPanel.setValidPositions(validPositions);
    }

    /**
     * 实现点击交叉点时的选子与走子逻辑：再次点击已选中的棋子则取消选择；未选中棋子或点击另一枚己方棋子时选中该棋子；否则尝试走子。
     * 首先游戏开始时selectedRowCol都是NoSelection一个恒为-1的常量，如果我鼠标点到外面去了就什么也不干，
     * 如果没点到棋子此时row不等于selectedRow（还是-1）,col也是，那clickedPiece就是null，那还是直接return,
     * 如果点到了，还是不等于，然后selectedRowCol记录下棋盘坐标。
     * 接着开始走子，我又点了个地方（下一步位置），row col又不等于刚刚selected的了，直接跳到最后尝试走子。然后clear掉，循环。
     *
     * @param row 被点击的行
     * @param col 被点击的列
     */
    private void handleClick(int row, int col) {
        if (row == selectedRow && col == selectedCol) {
            clearSelection();
            return;
        }
        Piece clickedPiece = board.getPieceAt(row, col);
        if (selectedRow == NO_SELECTION) {
            if (clickedPiece != null) {
                if (clickedPiece.isRed() == board.isRedTurn) {
                    select(row, col);
                    highlightValidPositions(row, col);
                }
            }
            return;
        }
        Piece selectedPiece = board.getPieceAt(selectedRow, selectedCol);
        if (clickedPiece != null && selectedPiece != null && clickedPiece.isRed() == selectedPiece.isRed()) {
            select(row, col);
            highlightValidPositions(row, col);
            return;
        }
        if (board.tryMove(selectedRow, selectedCol, row, col)) {
            boardPanel.syncPieces();
        }
        clearSelection(); // 点别的位置也取消
    }

    /**
     * 将指定交叉点上的棋子标记为已选中。
     *
     * @param row 选中棋子的行
     * @param col 选中棋子的列
     */
    private void select(int row, int col) {
        selectedRow = row;
        selectedCol = col;
        boardPanel.showSelection(row, col);
    }

    /**
     * 清除当前选择，并通知视图移除高亮。
     */
    private void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        boardPanel.showSelection(NO_SELECTION, NO_SELECTION);
        boardPanel.setValidPositions(null);
    }
}
