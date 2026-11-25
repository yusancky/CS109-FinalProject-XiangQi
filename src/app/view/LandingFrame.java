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
        root.setBackground(new Background(new BackgroundFill(BoardPanel.BOARD_BACKGROUND, CornerRadii.EMPTY, Insets.EMPTY)));
        setScene(new Scene(root, 600, 400));
    }
}
