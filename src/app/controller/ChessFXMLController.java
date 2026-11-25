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
package app.controller;

import app.model.Board;
import app.util.Svg;
import app.view.BoardPanel;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.transform.Scale;

public class ChessFXMLController {
    private Board board;
    private BoardPanel boardPanel;

    @FXML
    private Group boardContainer;

    @FXML
    private ImageView blackPlayerAvatar;

    @FXML
    private ImageView redPlayerAvatar;

    @FXML
    private Button newGameButton;

    @FXML
    private Button undoButton;

    @FXML
    private Button offerDrawButton;

    @FXML
    private Button resignButton;

    @FXML
    private Button saveButton;

    @FXML
    private Button backToMenuButton;

    /**
     * 将棋盘面板放入 FXML 的棋盘容器，并以棋盘中心为轴放大 1.1 倍。
     *
     * @param boardPanel 要装入的棋盘面板
     */
    public void setupBoardPanel(BoardPanel boardPanel) {
        this.boardPanel = boardPanel;
        this.board = boardPanel.getBoard();
        boardPanel.autosize();
        boardContainer.getChildren().setAll(boardPanel);
        double pivotX = boardPanel.getPrefWidth() / 2;
        double pivotY = boardPanel.getPrefHeight() / 2;
        boardContainer.getTransforms().setAll(new Scale(1.1, 1.1, pivotX, pivotY));

        setupAvatars();
    }

    private void setupAvatars() {
        blackPlayerAvatar.setImage(new Svg("/avatars/default/boss.svg")
                .toImage(64, "#003F43", "#EFDBB3"));
        redPlayerAvatar.setImage(new Svg("/avatars/default/character.svg")
                .toImage(64, "#ED6C00", "#EFDBB3"));
    }

    @FXML
    private void newGame() {}

    @FXML
    public void undo() {
        if (board == null || board.isGameOver()) {
            return;
        }
        if (board.moveHistory.size() >= 2) {
            board.withdrawMove();
            board.withdrawMove();
            boardPanel.syncPieces();
        }
    }

    @FXML
    private void offerDraw() {}

    @FXML
    private void resign() {
        if (board == null || board.isGameOver()) {
            return;
        }
        board.resign();
    }

    @FXML
    private void save() {}

    @FXML
    private void backToMenu() {}
}
