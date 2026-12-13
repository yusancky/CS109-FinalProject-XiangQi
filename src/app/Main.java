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
package app;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import app.gui.BoardPanel;
import app.gui.ChessController;
import app.gui.ChessFXMLController;
import app.gui.LandingFrame;
import app.engine.EngineDifficulty;
import app.engine.EngineFileResolver;
import app.engine.EnginePlayer;
import app.engine.PveOptions;
import app.model.Board;
import app.model.UserSession;
import app.util.AppSettings;
import app.util.BgmManager;
import app.util.JsonStore;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 程序入口，展示着陆页。
 */
public class Main extends Application {
    private static LandingFrame landingFrame;

    @Override
    public void start(Stage primaryStage) {
        AppSettings.ensureExists();
        AppSettings.applyVolume();
        BgmManager.getInstance().playDefaultBgm();
        UserSession.guestSession = false;
        landingFrame = new LandingFrame(Main::startGame, Main::startPvpGame);
        landingFrame.show();
    }

    public static void showLandingFrame() {
        landingFrame.showMenu();
        landingFrame.show();
    }

    @Override
    public void stop() {
        BgmManager.getInstance().stop();
    }

    public static void startGame() {
        var options = JsonStore.data().optJSONObject("gameOptions");
        String mode = options == null ? "pvp" : options.optString("mode", "pvp");
        switch (mode) {
            case "pve" -> startPveGame();
            case "pvp" -> startPvpGame();
            case "replay" -> startReplay();
            default -> startPvpGame();
        }
    }

    public static void startPvpGame() {
        Parent root;
        ChessFXMLController fxmlController;
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/app/view/fxml/chess_frame.fxml"));
            root = loader.load();
            fxmlController = loader.getController();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        Board board = new Board();
        BoardPanel panel = new BoardPanel(board);
        
        ChessController chessController = new ChessController(board, panel, fxmlController::resetTimer);
        
        fxmlController.setupBoardPanel(panel, chessController, false, List.of());

        Stage stage = new Stage();
        stage.setTitle("中国象棋 - 双人对弈");
        stage.setScene(new Scene(root, 1200, 800));
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();
    }

    private static void startPveGame() {
        Parent root;
        ChessFXMLController fxmlController;
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/app/view/fxml/chess_frame.fxml"));
            root = loader.load();
            fxmlController = loader.getController();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        Board board = new Board();
        BoardPanel panel = new BoardPanel(board);

        PveOptions options = PveOptions.fromJson(JsonStore.data());
        EnginePlayer enginePlayer = new EnginePlayer(
                EngineFileResolver.find(options.model, Path.of("engines")),
                options.model,
                EngineDifficulty.valueOf(options.effort.trim().toUpperCase()));
        ChessController chessController = new ChessController(board, panel,
                () -> {
                    panel.syncPieces();
                    fxmlController.resetTimer();
                },
                enginePlayer,
                options.fast);
        chessController.engineStart();

        fxmlController.setupBoardPanel(panel, chessController, false, List.of());

        Stage stage = new Stage();
        stage.setTitle("中国象棋 - 双人对弈");
        stage.setScene(new Scene(root, 1200, 800));
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();
    }

    public static void startReplay() {
        Parent root;
        ChessFXMLController fxmlController;
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/app/view/fxml/chess_frame.fxml"));
            root = loader.load();
            fxmlController = loader.getController();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        Board board = new Board();
        BoardPanel panel = new BoardPanel(board);

        ChessController chessController = new ChessController(board, panel, () -> {});

        fxmlController.setupReplay(panel, chessController, loadArchive());

        Stage stage = new Stage();
        stage.setTitle("中国象棋 - 棋谱复盘");
        stage.setScene(new Scene(root, 1200, 800));
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();
    }

    private static List<Integer> loadArchive() {
        JSONObject archives = JsonStore.data().optJSONObject("archives");
        JSONObject userArchives = archives == null ? null : archives.optJSONObject(UserSession.username);
        // TODO: 未来改为让用户选择要复盘的存档，目前直接取当前用户名下 cnt 对应的那份。无存档时暂不处理，未来给出提示并返回主菜单。
        JSONArray encoded = userArchives == null ? null : userArchives.optJSONArray(Integer.toString(userArchives.optInt("cnt", 0)));
        List<Integer> moves = new ArrayList<>();
        if (encoded != null) {
            for (int i = 0; i < encoded.length(); i++) {
                moves.add(encoded.optInt(i, 0));
            }
        }
        return moves;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
