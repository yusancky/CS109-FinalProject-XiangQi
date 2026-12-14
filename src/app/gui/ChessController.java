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
package app.gui;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.engine.EnginePlayer;
import app.model.Board;
import app.model.Move;
import app.model.piece.Piece;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

/**
 * 将棋盘上的鼠标点击转换为选子与走子操作。记录当前选中的棋子，并请求棋盘对走子进行校验与执行。
 */
public class ChessController implements EventHandler<MouseEvent> {
    private final Board board;
    private final BoardPanel boardPanel;
    private final Runnable onMoveCompleted;
    private final EnginePlayer enginePlayer;
    private final boolean aiRed;
    // 线程池在后台请求模型走子，避免阻塞 JavaFX UI 线程。
    private final ExecutorService worker = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "xiangqi-engine");
        thread.setDaemon(true);
        return thread;
    });
    private boolean isReplay;
    private int selectedRow = Board.NO_SELECTION;
    private int selectedCol = Board.NO_SELECTION;

    /**
     * 创建一个绑定到指定棋盘与视图的控制器。
     *
     * @param board      棋盘模型
     * @param boardPanel 用于命中测试与重绘的棋盘视图
     */
    public ChessController(Board board, BoardPanel boardPanel, Runnable onMoveCompleted) {
        this(board, boardPanel, onMoveCompleted, null, false);
    }

    public ChessController(Board board, BoardPanel boardPanel, Runnable onMoveCompleted,
                           EnginePlayer enginePlayer, boolean aiRed) {
        this.board = board;
        this.boardPanel = boardPanel;
        this.onMoveCompleted = onMoveCompleted;
        this.enginePlayer = enginePlayer;
        this.aiRed = aiRed;
    }

    public void engineStart() {
        if (enginePlayer == null || board.isGameOver() || board.isRedTurn != aiRed) {
            return;
        }
        List<Integer> history = List.copyOf(board.getEncodedMoves());
        worker.execute(() -> {
            Move move = enginePlayer.requestMove(history);
            Platform.runLater(() -> {
                if (move == null || board.isGameOver()) {
                    return;
                }
                board.tryMove(move.fromRow, move.fromCol, move.toRow, move.toCol);
                onMoveCompleted.run();
                engineStart();
            });
        });
    }

    public void engineCancelGame() {
        if (enginePlayer == null) {
            return;
        }
        enginePlayer.cancel();
    }

    public void engineRestartGame() {
        if (enginePlayer == null) {
            return;
        }
        engineCancelGame();
        enginePlayer.newGame();
        engineStart();
    }

    public boolean isPve() {
        return enginePlayer != null;
    }

    public boolean isAiRed() {
        return enginePlayer != null && aiRed;
    }

    public boolean isAiTurn() {
        return enginePlayer != null && !board.isGameOver() && board.isRedTurn == aiRed;
    }

    public void setIsReplay(boolean isReplay) {
        this.isReplay = isReplay;
    }

    /**
     * 处理鼠标按下事件：忽略非左键点击，将点击位置映射到棋盘交叉点，并委托给 {@link #handleClick(int, int)} 处理。
     *
     * @param event 鼠标事件
     */
    @Override
    public void handle(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        if (board.isGameOver() || isAiTurn()) {
            return;
        }
        Point hit = boardPanel.getIntersectionAt(event.getX(), event.getY());
        if (hit != null) {
            handleClick(hit.y, hit.x);
        }
    }

    /**
     * 计算指定棋子的合法落点并委托给视图显示。与走子执行共用 {@link Board#isLegalMove(int, int, int, int)}，
     * 保证落点标记与实际可执行的走法一致。
     *
     * @param row 棋子所在行
     * @param col 棋子所在列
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
     * 处理交叉点点击：再次点击已选棋子则取消选择；点击己方棋子则切换选中；否则尝试从已选棋子走子。
     *
     * @param row 被点击的行
     * @param col 被点击的列
     */
    private void handleClick(int row, int col) {
        // 再次点击已选棋子：取消选择
        if (row == selectedRow && col == selectedCol) {
            clearSelection();
            return;
        }

        Piece clickedPiece = board.getPieceAt(row, col);

        // 尚未选中棋子：只有当前回合方的棋子可以被选中
        if (selectedRow == Board.NO_SELECTION) {
            if (clickedPiece != null && clickedPiece.isRed == board.isRedTurn) {
                select(row, col);
            }
            return;
        }

        // 已有选中棋子：点击己方棋子则切换选中目标
        Piece selectedPiece = board.getPieceAt(selectedRow, selectedCol);
        if (clickedPiece != null && selectedPiece != null && clickedPiece.isRed == selectedPiece.isRed) {
            select(row, col);
            return;
        }

        if (isReplay) {
            clearSelection();
            return;
        }

        boolean moved = board.tryMove(selectedRow, selectedCol, row, col, this::clearSelection);
        if (moved) {
            onMoveCompleted.run();
            if (enginePlayer != null) {
                engineStart();
            }
        }
        clearSelection();
    }

    /**
     * 将指定交叉点上的棋子标记为已选中，显示选中高亮与合法落点。
     *
     * @param row 选中棋子的行
     * @param col 选中棋子的列
     */
    private void select(int row, int col) {
        selectedRow = row;
        selectedCol = col;
        boardPanel.showSelection(row, col);
        highlightValidPositions(row, col);
    }

    /**
     * 清除当前选择，并通知视图移除选中高亮与落点标记。
     */
    public void clearSelection() {
        selectedRow = Board.NO_SELECTION;
        selectedCol = Board.NO_SELECTION;
        boardPanel.showSelection(Board.NO_SELECTION, Board.NO_SELECTION);
        boardPanel.setValidPositions(null);
    }
}
