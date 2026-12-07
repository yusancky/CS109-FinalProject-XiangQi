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

import app.bridge.JsonBridge;
import app.model.UserSession;
import app.util.JsonStore;
import javafx.animation.PauseTransition;
import javafx.concurrent.Worker.State;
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
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import javafx.util.Duration;
import netscape.javascript.JSObject;

/**
 * 在同一窗口中实现登录入口和主菜单展示。
 */
public final class LandingFrame extends Stage {
    private enum SessionState {
        LOGGED_IN,
        GUEST,
        LOGGED_OUT
    }

    private final Runnable onStart;
    private final VBox root = new VBox(36);
    private final Scene menuScene = new Scene(root, 1200, 800);
    private final Scene loginScene;
    private WebView webView;
    private WebEngine engine;
    private String handledLoginUsername;

    /**
     * 创建着陆页窗口。
     */
    public LandingFrame(Runnable onStart) {
        this.onStart = onStart;
        setTitle("中国象棋");
        setWidth(1200);
        setHeight(800);
        setResizable(false);
        centerOnScreen();

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setBackground(new Background(new BackgroundFill(BoardPanel.BOARD_BACKGROUND, CornerRadii.EMPTY, Insets.EMPTY)));
        setScene(menuScene);
        refreshPage();

        webView = new WebView();
        engine = webView.getEngine();
        loginScene = new Scene(webView, 1200, 800);
        JsonBridge jsonBridge = new JsonBridge();
        JsonStore.onSave(
                data -> {
                    var currentUser = data.optJSONObject("currentUser");
                    String username = currentUser == null ? "" : currentUser.optString("username", "");
                    if (username.isBlank()) {
                        handledLoginUsername = null;
                        return;
                    }
                    if (username.equals(handledLoginUsername)) {
                        return;
                    }
                    handledLoginUsername = username;
                    UserSession.username = username;
                    UserSession.guestSession = false;
                    PauseTransition delay = new PauseTransition(Duration.seconds(1));
                    delay.setOnFinished(event -> showMenu());
                    delay.play();
                });
        engine.getLoadWorker()
              .stateProperty()
              .addListener((observable, oldState, newState) -> {
                  if (newState == State.SUCCEEDED) {
                      JSObject window = (JSObject) engine.executeScript("window");
                      window.setMember("jsonBridge", jsonBridge);
                  }
              });
        engine.load(getClass()
                .getResource("/app/view/html/user/login.html")
                .toExternalForm());
    }

    /**
     * 按当前会话状态重建页面按钮。
     */
    private void refreshPage() {
        Label title = new Label("中国象棋");
        title.setFont(Font.font("Serif", FontWeight.BOLD, 72));
        VBox.setMargin(title, new Insets(48, 0, 48, 0));

        switch (sessionState()) {
            case LOGGED_IN -> {
                Button startButton = createButton("快速开始", this::startGame);
                Button logoutButton = createButton("登出账号", () -> {
                    UserSession.setUsername(null);
                    refreshPage();
                });
                root.getChildren().setAll(title, startButton, logoutButton);
            }
            case GUEST -> {
                Button startButton = createButton("快速开始", this::startGame);
                Button loginButton = createButton("去登录", this::openLogin);
                root.getChildren().setAll(title, startButton, loginButton);
            }
            case LOGGED_OUT -> {
                Button loginButton = createButton("登录", this::openLogin);
                Button guestButton = createButton("暂不登录", () -> {
                    UserSession.guestSession = true;
                    refreshPage();
                });
                root.getChildren().setAll(title, loginButton, guestButton);
            }
        }
    }

    /**
     * 根据 {@link UserSession#username} 和 {@link UserSession#guestSession} 计算页面状态。
     */
    private static SessionState sessionState() {
        if (UserSession.username != null) {
            return SessionState.LOGGED_IN;
        }
        return UserSession.guestSession ? SessionState.GUEST : SessionState.LOGGED_OUT;
    }

    /**
     * 关闭着陆页并开始对局。
     */
    private void startGame() {
        close();
        onStart.run();
    }

    /**
     * 刷新并切回主菜单场景。
     */
    private void showMenu() {
        refreshPage();
        setScene(menuScene);
    }

    /**
     * 打开登录窗口。
     */
    private void openLogin() {
        setScene(loginScene);
        engine.load(getClass()
                .getResource("/app/view/html/user/login.html")
                .toExternalForm());
    }

    private Button createButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setFont(Font.font("SansSerif", 36));
        button.setOnAction(event -> action.run());
        return button;
    }
}
