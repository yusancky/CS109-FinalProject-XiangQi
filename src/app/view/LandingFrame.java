package app.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * 启动着陆页。显示“中国象棋”标题与“快速开始”按钮；点击“快速开始”按钮后，关闭着陆页，进入对局。
 */
public final class LandingFrame extends Stage {
    /**
     * 创建着陆页窗口。
     *
     * @param onStart 点击“快速开始”后的回调
     */
    public LandingFrame(Runnable onStart) {
        setTitle("中国象棋");
        setWidth(600);
        setHeight(400);
        setResizable(false);
        centerOnScreen();

        Label title = new Label("中国象棋");
        title.setFont(Font.font("Serif", FontWeight.BOLD, 48));

        Button startButton = new Button("快速开始");
        startButton.setFont(Font.font("SansSerif", 24));
        startButton.setOnAction(event -> {
            close();
            onStart.run();
        });

        VBox root = new VBox(24, title, startButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.setBackground(new Background(new BackgroundFill(
                BoardPanel.BOARD_BACKGROUND, CornerRadii.EMPTY, Insets.EMPTY)));
        setScene(new Scene(root, 600, 400));
    }
}
