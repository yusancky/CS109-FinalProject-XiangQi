/**
 * 程序入口。构建棋盘、窗口、面板与控制器，并在 Swing 事件线程上显示中国象棋窗口。
 */
import javax.swing.SwingUtilities;

import app.controller.ChessController;
import app.model.Board;
import app.view.BoardPanel;
import app.view.ChessFrame;

void main() {
    SwingUtilities.invokeLater(
            () -> {
                Board board = new Board();
                ChessFrame frame = new ChessFrame(board);
                BoardPanel panel = frame.getBoardPanel();
                ChessController controller = new ChessController(board, panel);

                panel.addMouseListener(controller);
                frame.setVisible(true);
            });
}
