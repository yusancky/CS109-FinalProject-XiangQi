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

import app.model.Board;
import app.model.Board.GameEndReason;
import app.model.Board.GameResult;
import app.model.UserSession;
import app.util.JsonStore;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import org.json.JSONArray;
import org.json.JSONObject;

public final class GameEndHandler {
    private final Board board;
    private final boolean isReplay;

    public GameEndHandler(Board board, boolean isReplay) {
        this.board = board;
        this.isReplay = isReplay;
    }

    public void onBoardUpdated() {
        if (!board.isGameOver()) {
            return;
        }
        if (!isReplay) {
            archiveGame();
        }
        showFinishingAlert(board.getGameResult(), board.getEndReason());
    }

    private void archiveGame() {
        if (!UserSession.isLoggedIn()) {
            return;
        }
        JSONObject root = JsonStore.data();
        JSONObject archives = root.optJSONObject("archives");
        if (archives == null) {
            archives = new JSONObject();
            root.put("archives", archives);
        }
        JSONObject userArchives = archives.optJSONObject(UserSession.username);
        if (userArchives == null) {
            userArchives = new JSONObject();
            archives.put(UserSession.username, userArchives);
        }
        int cnt = userArchives.optInt("cnt", 0);
        userArchives.put(Integer.toString(cnt + 1), new JSONArray(board.getEncodedMoves()));
        userArchives.put("cnt", cnt + 1);
        JsonStore.write();
    }

    private static void showFinishingAlert(GameResult gameResult, GameEndReason gameEndReason) {
        boolean redWon = gameResult == GameResult.RED_WIN;
        String message = switch (gameEndReason) {
            case CHECKMATE -> redWon ? "绝杀！红方获胜。" : "绝杀！黑方获胜。";
            case STALEMATE -> redWon ? "困毙！红方获胜。" : "困毙！黑方获胜。";
            case RESIGN -> redWon ? "黑方认输！红方获胜。" : "红方认输！黑方获胜。";
            case TIMEOUT -> redWon ? "黑方超时！红方获胜。" : "红方超时！黑方获胜。";
            case DRAW -> "双方和棋！游戏结束。";
        };
        Alert alert = new Alert(AlertType.NONE);
        alert.getDialogPane().setStyle("-fx-font-family: 'Source Han Serif SC';");
        alert.getDialogPane().setHeader(null);
        alert.getDialogPane().setContentText(message);
        alert.setTitle("游戏结束");
        ButtonType okButton = new ButtonType("确定", ButtonData.OK_DONE);
        alert.getDialogPane()
             .getButtonTypes()
             .setAll(okButton);
        alert.showAndWait();
    }
}
