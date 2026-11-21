package app.view;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * 应用程序窗口。它将 {@link BoardPanel} 作为内容托管。
 */
public final class ChessFrame extends Stage {
    private static final int FRAME_SIZE = 1000;

    /**
     * 为给定棋盘创建窗口，并构建其棋盘面板。
     *
     * @param boardPanel 要显示的棋盘面板
     */
    public ChessFrame(BoardPanel boardPanel) {
        setTitle("中国象棋");
        StackPane root = new StackPane(boardPanel);
        root.setBackground(new Background(new BackgroundFill(BoardPanel.BOARD_BACKGROUND, CornerRadii.EMPTY, Insets.EMPTY)));
        setScene(new Scene(root, FRAME_SIZE, FRAME_SIZE));
        setResizable(false);
        centerOnScreen();
    }
}
