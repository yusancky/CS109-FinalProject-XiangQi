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
import app.util.AppSettings;
import app.util.JsonStore;
import javafx.animation.PauseTransition;
import javafx.beans.value.ChangeListener;
import javafx.concurrent.Worker.State;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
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

    private final Runnable startGame;
    private final Runnable startQuickGame;
    private final VBox root = new VBox(36);
    private WebView webView;
    private WebEngine engine;
    private String handledLoginUsername;

    /**
     * 创建着陆页窗口。
     */
    public LandingFrame(Runnable onGameStart, Runnable onQuickStart) {
        this.startGame = onGameStart;
        this.startQuickGame = onQuickStart;
        setTitle("中国象棋");
        setWidth(1200);
        setHeight(800);
        setResizable(false);
        centerOnScreen();

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setBackground(new Background(new BackgroundFill(BoardPanel.BOARD_BACKGROUND, CornerRadii.EMPTY, Insets.EMPTY)));
        refreshPage();

        webView = new WebView();
        engine = webView.getEngine();
        setScene(new Scene(new StackPane(webView, root), 1200, 800));
        JsonBridge jsonBridge = new JsonBridge();
        SettingsBridge settingsBridge = new SettingsBridge(this::showMenu);
        var savedUser = JsonStore.data().optJSONObject("currentUser");
        String savedUsername = savedUser == null ? "" : savedUser.optString("username", "");
        handledLoginUsername = savedUsername.isBlank() ? null : savedUsername;
        JsonStore.onSave(
                data -> {
                    if (engine.getLocation().contains("chess-mode-select") && data.optJSONObject("gameOptions") != null) {
                        startSelectedGame();
                        return;
                    }
                    AppSettings.applyVolume();
                    var currentUser = data.optJSONObject("currentUser");
                    String username = currentUser == null ? "" : currentUser.optString("username", "");
                    if (username.isBlank()) {
                        handledLoginUsername = null;
                        UserSession.username = null;
                        UserSession.guestSession = false;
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
                      window.setMember("settingsBridge", settingsBridge);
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
        title.setFont(Font.font("Source Han Serif SC", 72));
        VBox.setMargin(title, new Insets(48, 0, 48, 0));

        switch (sessionState()) {
            case LOGGED_IN -> {
                Button startButton = createButton("开始", this::openModeSelection);
                Button settingsButton = createButton("设置", this::openSettings);
                root.getChildren().setAll(title, startButton, settingsButton);
            }
            case GUEST -> {
                Button startButton = createButton("快速开始", this::quickStart);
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
        if (UserSession.isLoggedIn()) {
            return SessionState.LOGGED_IN;
        }
        return UserSession.guestSession ? SessionState.GUEST : SessionState.LOGGED_OUT;
    }

    /**
     * 关闭着陆页并开始本地双人对局。
     */
    private void quickStart() {
        close();
        startQuickGame.run();
    }

    /**
     * 关闭着陆页并按模式选择结果开始对局。
     */
    private void startSelectedGame() {
        close();
        startGame.run();
    }

    /**
     * 打开模式选择页。
     */
    private void openModeSelection() {
        loadWebPage(getClass()
                .getResource("/app/view/react/chess-mode-select/dist/index.html")
                .toExternalForm());
    }

    /**
     * 刷新并切回主菜单场景。
     */
    public void showMenu() {
        refreshPage();
        root.setVisible(true);
        root.setManaged(true);
    }

    /**
     * 在 WebView 中打开登录页。
     */
    private void openLogin() {
        loadWebPage(getClass()
                .getResource("/app/view/html/user/login.html")
                .toExternalForm());
    }

    /**
     * 在 WebView 中打开设置页。
     */
    private void openSettings() {
        loadWebPage(getClass()
                .getResource("/app/view/html/settings/index.html")
                .toExternalForm());
    }

    /**
     * 使用 WebView 加载页面后等待首帧绘制完成，再展示。
     */
    private void loadWebPage(String url) {
        @SuppressWarnings("unchecked")
        ChangeListener<State>[] listener = new ChangeListener[1];
        listener[0] = (observable, oldState, newState) -> {
            if (newState != State.SUCCEEDED && newState != State.FAILED) {
                return;
            }
            observable.removeListener(listener[0]);
            if (newState == State.SUCCEEDED) {
                root.setVisible(false);
                root.setManaged(false);
            }
        };
        engine.getLoadWorker()
              .stateProperty()
              .addListener(listener[0]);
        engine.load(url);
    }

    private Button createButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setFont(Font.font("Source Han Serif SC", 36));
        button.setOnAction(event -> action.run());
        return button;
    }

    /** 设置页返回主菜单时需要调用。 */
    public static final class SettingsBridge {
        private final Runnable onClose;

        public SettingsBridge(Runnable onClose) {
            this.onClose = onClose;
        }

        public void closeSettings() {
            onClose.run();
        }
    }
}
