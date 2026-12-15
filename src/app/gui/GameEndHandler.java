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
import app.model.GameArchive;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;

public final class GameEndHandler {
    private final Board board;
    private final ChessController chessController;
    private final boolean isPvp;
    private boolean gameOverNotified;

    public GameEndHandler(Board board, ChessController chessController, boolean isPvp) {
        this.board = board;
        this.chessController = chessController;
        this.isPvp = isPvp;
    }

    public void onBoardUpdated() {
        if (!board.isGameOver()) {
            gameOverNotified = false;
            return;
        }
        chessController.clearSelection();
        if (gameOverNotified) {
            return;
        }
        gameOverNotified = true;
        if (isPvp) {
            GameArchive.whenGameFinish(board.getEncodedMoves());
        }
        GameResult result = board.getGameResult();
        GameEndReason reason = board.getEndReason();
        Platform.runLater(() -> showFinishingAlert(result, reason));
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
