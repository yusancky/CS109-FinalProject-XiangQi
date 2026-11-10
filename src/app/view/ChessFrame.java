package app.view;

import app.model.Board;

import javax.swing.JFrame;

/**
 * 应用程序窗口。它将 {@link BoardPanel} 作为内容面板托管。
 */
public final class ChessFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    // 窗口尺寸（宽高相等，单位：像素）
    private static final int FRAME_SIZE = 1000;

    private final BoardPanel boardPanel;

    /**
     * 为给定棋盘创建窗口，并构建其棋盘面板。
     *
     * @param board 要显示的棋盘模型
     */
    public ChessFrame(Board board) {
        super("中国象棋");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        boardPanel = new BoardPanel(board);
        setContentPane(boardPanel);
        setSize(FRAME_SIZE, FRAME_SIZE);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    /**
     * 返回本窗口托管的棋盘面板。
     *
     * @return 棋盘面板
     */
    public BoardPanel getBoardPanel() {
        return boardPanel;
    }
}
