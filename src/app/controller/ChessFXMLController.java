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

import app.Main;
import app.model.Board;
import app.util.Svg;
import app.view.BoardPanel;
import app.view.LandingFrame;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import javafx.util.Duration;

public class ChessFXMLController {
    private static final Duration TABLE_ANIMATION_DURATION = Duration.millis(250);
    private static final double TABLE_EXPANDED_MAX_HEIGHT = 500;

    private Board board;
    private BoardPanel boardPanel;

    @FXML
    private Group boardContainer;

    @FXML
    private ImageView blackPlayerAvatar;

    @FXML
    private ImageView redPlayerAvatar;

    @FXML
    private ImageView timeIcon;

    @FXML
    private ImageView timeDigit1;

    @FXML
    private ImageView timeDigit2;

    @FXML
    private TableView<MoveHistoryRow> moveHistoryTable;

    @FXML
    private TableColumn<MoveHistoryRow, Number> moveNumberColumn;

    @FXML
    private TableColumn<MoveHistoryRow, String> moveRedColumn;

    @FXML
    private TableColumn<MoveHistoryRow, String> moveBlackColumn;

    private final ObservableList<MoveHistoryRow> moveHistoryRows = FXCollections.observableArrayList();

    @FXML
    private HBox moveHistoryTableControl;

    @FXML
    private ImageView moveHistoryTableControlLeft;

    @FXML
    private Label moveHistoryTableControlLabel;

    @FXML
    private ImageView moveHistoryTableControlRight;

    private Image arrowUp;

    private Image arrowDown;

    private boolean moveHistoryTableExpanded = true;

    private Timeline tableAnimation;

    private static class MoveHistoryRow {
        public final int moveNumber;
        public final String redMove;
        public final String blackMove;

        private MoveHistoryRow(int moveNumber, String redMove, String blackMove) {
            this.moveNumber = moveNumber;
            this.redMove = redMove;
            this.blackMove = blackMove;
        }
    }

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
        setupMoveHistoryTable();
    }

    private void setupAvatars() {
        blackPlayerAvatar.setImage(new Svg("/images/icons/avatars-default/boss.svg")
                .toImage(64, "#003F43", "#EFDBB3"));
        redPlayerAvatar.setImage(new Svg("/images/icons/avatars-default/character.svg")
                .toImage(64, "#ED6C00", "#EFDBB3"));
    }

    private void setupMoveHistoryTable() {
        arrowUp = new Svg("/images/icons/ui/arrow-up.svg").toImage(64, "#003F43", "#EFDBB3");
        arrowDown = new Svg("/images/icons/ui/arrow-down.svg").toImage(64, "#003F43", "#EFDBB3");
        moveHistoryTableControlLeft.setImage(arrowUp);
        moveHistoryTableControlLabel.setText("收起棋谱栏");
        moveHistoryTableControlRight.setImage(arrowUp);
        moveHistoryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        moveHistoryTable.setItems(moveHistoryRows);
        moveNumberColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().moveNumber));
        moveRedColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().redMove));
        moveBlackColumn.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().blackMove));
        board.moveHistory.addListener((ListChangeListener<Object>) change -> refreshMoveHistoryTable());
        refreshMoveHistoryTable();
    }

    private void refreshMoveHistoryTable() {
        moveHistoryRows.clear();
        for (int i = 0; i < board.moveHistory.size(); i += 2) {
            Object redMove = board.moveHistory.get(i);
            Object blackMove = i + 1 < board.moveHistory.size() ? board.moveHistory.get(i + 1) : null;
            moveHistoryRows.add(
                    new MoveHistoryRow(i / 2 + 1, redMove.toString(),
                            blackMove == null ? "" : blackMove.toString()));
        }
    }

    @FXML
    private void toggleMoveHistoryTable() {
        moveHistoryTableExpanded = !moveHistoryTableExpanded;
        boolean show = moveHistoryTableExpanded;
        var arrow = show ? arrowUp : arrowDown;
        moveHistoryTableControlLeft.setImage(arrow);
        moveHistoryTableControlLabel.setText(show ? "收起棋谱栏" : "展开棋谱栏");
        moveHistoryTableControlRight.setImage(arrow);

        if (tableAnimation != null) {
            tableAnimation.stop();
        }
        if (show) {
            moveHistoryTable.setVisible(true);
            moveHistoryTable.setManaged(true);
        }
        tableAnimation = new Timeline(
                new KeyFrame(TABLE_ANIMATION_DURATION,
                        new KeyValue(moveHistoryTable.maxHeightProperty(), show ? TABLE_EXPANDED_MAX_HEIGHT : 0, Interpolator.EASE_BOTH)));
        tableAnimation.setOnFinished(event -> {
            if (!show) {
                moveHistoryTable.setVisible(false);
                moveHistoryTable.setManaged(false);
            }
        });
        tableAnimation.play();
    }

    @FXML
    private void newGame() {
        while (!board.moveHistory.isEmpty()) {
            board.withdrawMove();
        }
        boardPanel.syncPieces();
    }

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
    private void backToMenu() {
        Stage currentStage = (Stage) boardPanel.getScene().getWindow();
        currentStage.close();
        LandingFrame landingFrame = new LandingFrame(Main::startGame);
        landingFrame.show();
    }
}
